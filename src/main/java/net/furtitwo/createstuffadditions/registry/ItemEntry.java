package net.furtitwo.createstuffadditions.registry;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Fabric replacement for NeoForge's {@code DeferredItem<T>}. */
public class ItemEntry<T extends Item> extends RegistryEntry<Item, T> implements ItemLike {
	protected ItemEntry(ResourceKey<Item> key, Holder<Item> holder) {
		super(key, holder);
	}

	@Override
	public Item asItem() {
		return get();
	}

	public ItemStack toStack() {
		return toStack(1);
	}

	public ItemStack toStack(int count) {
		return new ItemStack(get(), count);
	}
}
