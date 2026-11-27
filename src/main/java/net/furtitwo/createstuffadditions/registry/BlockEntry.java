package net.furtitwo.createstuffadditions.registry;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/** Fabric replacement for NeoForge's {@code DeferredBlock<T>}. */
public class BlockEntry<T extends Block> extends RegistryEntry<Block, T> implements ItemLike {
	protected BlockEntry(ResourceKey<Block> key, Holder<Block> holder) {
		super(key, holder);
	}

	@Override
	public Item asItem() {
		return get().asItem();
	}
}
