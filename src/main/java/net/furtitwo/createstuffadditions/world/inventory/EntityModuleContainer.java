package net.furtitwo.createstuffadditions.world.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric replacement for the NeoForge {@code CombinedInvWrapper(ItemStackHandler, EntityHandsInvWrapper, EntityArmorInvWrapper)}
 * of the drone modules: a vanilla {@link Container} whose first slots are the module storage, followed by the two hands
 * (main, off) and the four armor slots (feet, legs, chest, head), in the same order as the NeoForge wrappers.
 * <p>
 * The storage keeps the {@code ItemStackHandler} slot limit of 64 and its NBT layout ({"Items": [{Slot, ...}], "Size"}).
 */
public class EntityModuleContainer implements Container {
	private static final EquipmentSlot[] EQUIPMENT = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

	private final Mob entity;
	private final SimpleContainer storage;

	public EntityModuleContainer(Mob entity, int storageSlots) {
		this.entity = entity;
		this.storage = new SimpleContainer(storageSlots) {
			@Override
			public int getMaxStackSize() {
				return 64;
			}
		};
	}

	/** The module storage only (no hands / armor). */
	public SimpleContainer getStorage() {
		return storage;
	}

	@Override
	public int getContainerSize() {
		return storage.getContainerSize() + EQUIPMENT.length;
	}

	@Override
	public boolean isEmpty() {
		for (int i = 0; i < getContainerSize(); i++) {
			if (!getItem(i).isEmpty())
				return false;
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		if (slot < 0 || slot >= getContainerSize())
			return ItemStack.EMPTY;
		if (slot < storage.getContainerSize())
			return storage.getItem(slot);
		return entity.getItemBySlot(EQUIPMENT[slot - storage.getContainerSize()]);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		if (slot < 0 || slot >= getContainerSize())
			return ItemStack.EMPTY;
		if (slot < storage.getContainerSize())
			return storage.removeItem(slot, amount);
		ItemStack current = getItem(slot);
		if (current.isEmpty() || amount <= 0)
			return ItemStack.EMPTY;
		ItemStack remaining = current.copy();
		ItemStack removed = remaining.split(amount);
		setItem(slot, remaining);
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		if (slot < 0 || slot >= getContainerSize())
			return ItemStack.EMPTY;
		if (slot < storage.getContainerSize())
			return storage.removeItemNoUpdate(slot);
		ItemStack current = getItem(slot);
		entity.setItemSlot(EQUIPMENT[slot - storage.getContainerSize()], ItemStack.EMPTY);
		return current;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot < 0 || slot >= getContainerSize())
			return;
		if (slot < storage.getContainerSize()) {
			storage.setItem(slot, stack);
		} else {
			entity.setItemSlot(EQUIPMENT[slot - storage.getContainerSize()], stack);
		}
	}

	@Override
	public int getMaxStackSize() {
		return 64;
	}

	@Override
	public void setChanged() {
		storage.setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return entity.isAlive();
	}

	@Override
	public void clearContent() {
		storage.clearContent();
		for (EquipmentSlot slot : EQUIPMENT)
			entity.setItemSlot(slot, ItemStack.EMPTY);
	}

	/** Same layout as NeoForge {@code ItemStackHandler.serializeNBT}, so the "InventoryCustom" tag keeps its shape. */
	public CompoundTag saveStorage(HolderLookup.Provider provider) {
		ListTag items = new ListTag();
		for (int i = 0; i < storage.getContainerSize(); i++) {
			ItemStack stack = storage.getItem(i);
			if (!stack.isEmpty()) {
				CompoundTag itemTag = new CompoundTag();
				itemTag.putInt("Slot", i);
				items.add(stack.save(provider, itemTag));
			}
		}
		CompoundTag tag = new CompoundTag();
		tag.put("Items", items);
		tag.putInt("Size", storage.getContainerSize());
		return tag;
	}

	/** Same layout as NeoForge {@code ItemStackHandler.deserializeNBT}. */
	public void loadStorage(HolderLookup.Provider provider, CompoundTag tag) {
		storage.clearContent();
		ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);
		for (int i = 0; i < items.size(); i++) {
			CompoundTag itemTag = items.getCompound(i);
			int slot = itemTag.getInt("Slot");
			if (slot >= 0 && slot < storage.getContainerSize())
				ItemStack.parse(provider, itemTag).ifPresent(stack -> storage.setItem(slot, stack));
		}
	}
}
