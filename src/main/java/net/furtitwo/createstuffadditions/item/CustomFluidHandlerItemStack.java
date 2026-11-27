package net.furtitwo.createstuffadditions.item;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantItemStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;

import net.furtitwo.createstuffadditions.fuel.FluidAmount;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Multi-tank fluid storage kept in the item's {@code minecraft:custom_data} ("Fluid&lt;i&gt;" / "Amount&lt;i&gt;", in mB),
 * each tank restricted to a fluid tag. Same NBT layout as the NeoForge version, so existing items keep their fluid.
 * <p>
 * PORT: was a NeoForge {@code IFluidHandlerItem} registered as {@code Capabilities.FluidHandler.ITEM}. On Fabric:
 * <ul>
 * <li>the mod's own code uses this class directly (mB, changes the stack in place, like the NeoForge handler did),
 * obtained through {@code FuelStorage.handler(stack)};</li>
 * <li>other mods (Create spouts, item drains, ...) see a {@code Storage<FluidVariant>} built by {@link #storage},
 * registered on {@code FluidStorage.ITEM} in {@code ModCapabilities}. It goes through {@link ContainerItemContext}
 * and transactions, and converts mB to droplets (x81).</li>
 * </ul>
 */
public class CustomFluidHandlerItemStack {
	private final ItemStack container;
	private final int[] capacities;
	private final TagKey<Fluid>[] fluidTags;
	private static final String TAG_FLUID = "Fluid";
	private static final String TAG_AMOUNT = "Amount";

	// Single tank constructor
	@SuppressWarnings("unchecked")
	public CustomFluidHandlerItemStack(ItemStack container, int capacity, TagKey<Fluid> fluidTag) {
		this(container, new int[]{capacity}, new TagKey[]{fluidTag});
	}

	// Multi tank constructor
	public CustomFluidHandlerItemStack(ItemStack container, int[] capacities, TagKey<Fluid>[] fluidTags) {
		this.container = container;
		this.capacities = capacities;
		this.fluidTags = fluidTags;
		if (capacities.length != fluidTags.length) {
			throw new IllegalArgumentException("capacities and fluidTags length mismatch");
		}
	}

	public static int fillTank(ItemStack stack, FluidAmount fluid, boolean simulate) {
		if (stack == null || fluid == null || fluid.isEmpty())
			return 0;
		CustomFluidHandlerItemStack handler = FuelStorage.handler(stack);
		if (handler == null)
			return 0;
		return handler.fill(fluid, simulate);
	}

	public static FluidAmount drainTank(ItemStack stack, FluidAmount fluid, boolean simulate) {
		if (stack == null || fluid == null || fluid.isEmpty())
			return FluidAmount.EMPTY;
		CustomFluidHandlerItemStack handler = FuelStorage.handler(stack);
		if (handler == null)
			return FluidAmount.EMPTY;
		return handler.drain(fluid, simulate);
	}

	// ---- NBT layout, shared by the in-place handler and the Transfer API storage ----

	private static String fluidKey(int tank) {
		return TAG_FLUID + tank;
	}

	private static String amountKey(int tank) {
		return TAG_AMOUNT + tank;
	}

	static FluidAmount readTank(CustomData data, int tank) {
		CompoundTag tag = data.copyTag();
		String fluidKey = fluidKey(tank);
		if (!tag.contains(fluidKey))
			return FluidAmount.EMPTY;
		ResourceLocation id = ResourceLocation.tryParse(tag.getString(fluidKey));
		if (id == null)
			return FluidAmount.EMPTY;
		Fluid fluid = BuiltInRegistries.FLUID.get(id);
		if (fluid == null || fluid == Fluids.EMPTY)
			return FluidAmount.EMPTY;
		return new FluidAmount(fluid, tag.getInt(amountKey(tank)));
	}

	static void writeTank(ItemStack stack, int tank, FluidAmount fluid) {
		CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		if (fluid.isEmpty()) {
			tag.remove(fluidKey(tank));
			tag.remove(amountKey(tank));
		} else {
			tag.putString(fluidKey(tank), BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString());
			tag.putInt(amountKey(tank), fluid.getAmount());
		}
		if (tag.isEmpty())
			stack.remove(DataComponents.CUSTOM_DATA);
		else
			stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
	}

	private FluidAmount getStoredFluid(int tank) {
		return readTank(container.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY), tank);
	}

	private void setStoredFluid(int tank, FluidAmount stack) {
		writeTank(container, tank, stack);
	}

	// ---- in-place handler (mB), same contract as the NeoForge IFluidHandlerItem ----

	public ItemStack getContainer() {
		return container;
	}

	public int getTanks() {
		return capacities.length;
	}

	public FluidAmount getFluidInTank(int tank) {
		if (tank < 0 || tank >= getTanks())
			return FluidAmount.EMPTY;
		return getStoredFluid(tank);
	}

	public int getTankCapacity(int tank) {
		if (tank < 0 || tank >= getTanks())
			return 0;
		return capacities[tank];
	}

	public boolean isFluidValid(int tank, FluidAmount stack) {
		if (tank < 0 || tank >= getTanks())
			return false;
		return !stack.isEmpty() && stack.getFluid().is(fluidTags[tank]);
	}

	/** Fills the first tank accepting the fluid; returns the mB accepted. */
	public int fill(FluidAmount resource, boolean simulate) {
		if (resource.isEmpty())
			return 0;
		for (int tank = 0; tank < getTanks(); tank++) {
			if (!isFluidValid(tank, resource))
				continue;
			FluidAmount current = getStoredFluid(tank);
			// Different fluid already inside
			if (!current.isEmpty() && !current.isFluidEqual(resource))
				continue;
			int space = getTankCapacity(tank) - current.getAmount();
			if (space <= 0)
				continue;
			int fillAmount = Math.min(space, resource.getAmount());
			if (!simulate) {
				Fluid fluid = current.isEmpty() ? resource.getFluid() : current.getFluid();
				setStoredFluid(tank, new FluidAmount(fluid, current.getAmount() + fillAmount));
			}
			return fillAmount;
		}
		return 0;
	}

	public FluidAmount drain(FluidAmount resource, boolean simulate) {
		if (resource.isEmpty())
			return FluidAmount.EMPTY;
		for (int tank = 0; tank < getTanks(); tank++) {
			FluidAmount current = getStoredFluid(tank);
			if (current.isEmpty() || !current.isFluidEqual(resource))
				continue;
			int drained = Math.min(resource.getAmount(), current.getAmount());
			if (!simulate)
				setStoredFluid(tank, current.withAmount(current.getAmount() - drained));
			return new FluidAmount(current.getFluid(), drained);
		}
		return FluidAmount.EMPTY;
	}

	public FluidAmount drain(int maxDrain, boolean simulate) {
		if (maxDrain <= 0)
			return FluidAmount.EMPTY;
		for (int tank = 0; tank < getTanks(); tank++) {
			FluidAmount current = getStoredFluid(tank);
			if (current.isEmpty())
				continue;
			int drained = Math.min(maxDrain, current.getAmount());
			if (!simulate)
				setStoredFluid(tank, current.withAmount(current.getAmount() - drained));
			return new FluidAmount(current.getFluid(), drained);
		}
		return FluidAmount.EMPTY;
	}

	// ---- Fabric Transfer API view ----

	/** {@code Storage<FluidVariant>} for {@code FluidStorage.ITEM}: one slot per tank, amounts in droplets. */
	public static Storage<FluidVariant> storage(ContainerItemContext context, int[] capacities, TagKey<Fluid>[] fluidTags) {
		if (capacities.length != fluidTags.length)
			throw new IllegalArgumentException("capacities and fluidTags length mismatch");
		List<TankStorage> tanks = new ArrayList<>(capacities.length);
		for (int i = 0; i < capacities.length; i++)
			tanks.add(new TankStorage(context, i, capacities[i], fluidTags[i]));
		return new CombinedStorage<>(tanks);
	}

	private static final class TankStorage extends SingleVariantItemStorage<FluidVariant> {
		private final int tank;
		private final int capacityMb;
		private final TagKey<Fluid> fluidTag;

		TankStorage(ContainerItemContext context, int tank, int capacityMb, TagKey<Fluid> fluidTag) {
			super(context);
			this.tank = tank;
			this.capacityMb = capacityMb;
			this.fluidTag = fluidTag;
		}

		private static CustomData data(ItemVariant variant) {
			CustomData data = variant.getComponentMap().get(DataComponents.CUSTOM_DATA);
			return data == null ? CustomData.EMPTY : data;
		}

		@Override
		protected FluidVariant getBlankResource() {
			return FluidVariant.blank();
		}

		@Override
		protected FluidVariant getResource(ItemVariant currentVariant) {
			FluidAmount stored = readTank(data(currentVariant), tank);
			return stored.isEmpty() ? FluidVariant.blank() : FluidVariant.of(stored.getFluid());
		}

		@Override
		protected long getAmount(ItemVariant currentVariant) {
			FluidAmount stored = readTank(data(currentVariant), tank);
			return stored.isEmpty() ? 0 : FluidAmount.toDroplets(stored.getAmount());
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return FluidAmount.toDroplets(capacityMb);
		}

		@Override
		protected ItemVariant getUpdatedVariant(ItemVariant currentVariant, FluidVariant newResource, long newAmount) {
			ItemStack stack = currentVariant.toStack();
			int mb = FluidAmount.toMb(newAmount);
			writeTank(stack, tank, newResource.isBlank() || mb <= 0 ? FluidAmount.EMPTY : new FluidAmount(newResource.getFluid(), mb));
			return ItemVariant.of(stack);
		}

		@Override
		protected boolean canInsert(FluidVariant resource) {
			return !resource.hasComponents() && resource.getFluid().is(fluidTag);
		}

		// Amounts are stored in whole mB: only move multiples of 81 droplets so nothing is lost in the conversion.
		@Override
		public long insert(FluidVariant insertedVariant, long maxAmount, TransactionContext transaction) {
			return super.insert(insertedVariant, maxAmount - maxAmount % FluidAmount.DROPLETS_PER_MB, transaction);
		}

		@Override
		public long extract(FluidVariant extractedVariant, long maxAmount, TransactionContext transaction) {
			return super.extract(extractedVariant, maxAmount - maxAmount % FluidAmount.DROPLETS_PER_MB, transaction);
		}
	}
}
