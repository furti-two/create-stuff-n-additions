package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.furtitwo.createstuffadditions.item.CustomFluidHandlerItemStack;

import net.neoforged.neoforge.common.ModConfigSpec;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * Fluid storage of every tank and fuelable item. Fuelable items get tanks matching their {@link FuelType}
 * automatically; capacities are config values in display units, stored in mB (x10).
 * <p>
 * PORT: NeoForge {@code RegisterCapabilitiesEvent} -> Fabric Transfer API. {@link #init()} (called from onInitialize,
 * after the items are registered) records which item gets which tanks and registers one {@code FluidStorage.ITEM}
 * fallback provider, so other mods see the tanks as {@code Storage<FluidVariant>}. Fuelable items are resolved at
 * lookup time ({@code instanceof FuelableItem}), which replaces the NeoForge loop over the item registry and also
 * covers items registered after {@link #init()}. Capacities are read from the config lazily, every time a handler is built.
 */
public final class ModCapabilities {
	/** Tank layout of one item: fuel type (tank count and fluid tags) and per-tank capacity in mB. */
	public record TankSpec(FuelType type, IntSupplier capacityMb) {
		public int[] capacities() {
			int[] capacities = new int[type.tankCount()];
			Arrays.fill(capacities, capacityMb.getAsInt());
			return capacities;
		}

		public CustomFluidHandlerItemStack handler(ItemStack stack) {
			return new CustomFluidHandlerItemStack(stack, capacities(), type.fluidTags());
		}
	}

	private static final Map<Item, TankSpec> SPECS = new IdentityHashMap<>();
	private static final TankSpec[] FUELABLE_SPECS = new TankSpec[FuelType.values().length];
	private static boolean initialized;

	private ModCapabilities() {
	}

	public static void init() {
		if (initialized)
			return;
		initialized = true;
		// Tanks
		tank(CreateSaModItems.SMALL_FILLING_TANK.get(), ModCapabilities::smallCapacity, FuelType.HYDRAULIC);
		tank(CreateSaModItems.MEDIUM_FILLING_TANK.get(), ModCapabilities::mediumCapacity, FuelType.HYDRAULIC);
		tank(CreateSaModItems.LARGE_FILLING_TANK.get(), ModCapabilities::largeCapacity, FuelType.HYDRAULIC);
		tank(CreateSaModItems.SMALL_FUELING_TANK.get(), ModCapabilities::smallCapacity, FuelType.HEAT);
		tank(CreateSaModItems.MEDIUM_FUELING_TANK.get(), ModCapabilities::mediumCapacity, FuelType.HEAT);
		tank(CreateSaModItems.LARGE_FUELING_TANK.get(), ModCapabilities::largeCapacity, FuelType.HEAT);
		// Gadgets not yet on the FuelableItem API
		tank(CreateSaModItems.BLOCK_PICKER.get(), ModCapabilities::gadgetCapacity, FuelType.HYDRAULIC);
		tank(CreateSaModItems.GRAPPLIN_WHISK.get(), ModCapabilities::gadgetCapacity, FuelType.HEAT);
		tank(CreateSaModItems.FLAMETHROWER.get(), ModCapabilities::gadgetCapacity, FuelType.HEAT);
		tank(CreateSaModItems.PORTABLE_DRILL.get(), ModCapabilities::gadgetCapacity, FuelType.STEAM);
		// Every FuelableItem (jetpacks, exoskeletons, ...) is handled by spec() at lookup time.
		FluidStorage.ITEM.registerFallback((stack, context) -> {
			TankSpec spec = spec(stack.getItem());
			return spec == null ? null : CustomFluidHandlerItemStack.storage(context, spec.capacities(), spec.type().fluidTags());
		});
	}

	private static void tank(Item item, IntSupplier capacityMb, FuelType type) {
		SPECS.put(item, new TankSpec(type, capacityMb));
	}

	/** Tank layout of {@code item}, or null when it stores no fluid. */
	@Nullable
	public static TankSpec spec(Item item) {
		TankSpec spec = SPECS.get(item);
		if (spec != null)
			return spec;
		if (item instanceof FuelableItem fuelable) {
			FuelType type = fuelable.getFuelType();
			TankSpec cached = FUELABLE_SPECS[type.ordinal()];
			if (cached == null)
				FUELABLE_SPECS[type.ordinal()] = cached = new TankSpec(type, ModCapabilities::gadgetCapacity);
			return cached;
		}
		return null;
	}

	/** The mod's own handler for {@code stack} (changes the stack in place), or null. */
	@Nullable
	public static CustomFluidHandlerItemStack handler(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		TankSpec spec = spec(stack.getItem());
		return spec == null ? null : spec.handler(stack);
	}

	// ---- capacities (config is in display units, x10 = mB), read lazily ----

	private static int smallCapacity() {
		return mb(CreateSaConfigConfiguration.SMALLTANKCAPACITY, 800);
	}

	private static int mediumCapacity() {
		return mb(CreateSaConfigConfiguration.MEDIUMTANKCAPACITY, 1600);
	}

	private static int largeCapacity() {
		return mb(CreateSaConfigConfiguration.LARGETANKCAPACITY, 3200);
	}

	private static int gadgetCapacity() {
		return mb(CreateSaConfigConfiguration.GADGETCAPACITY, 1600);
	}

	private static int mb(ModConfigSpec.ConfigValue<Double> value, double fallback) {
		double units;
		try {
			units = value.get();
		} catch (IllegalStateException e) {
			// Config not loaded yet (very early lookup): use the default value
			units = fallback;
		}
		return (int) Math.round(units) * 10;
	}
}
