package net.furtitwo.createstuffadditions.init;

import net.minecraft.world.level.block.Block;

import net.furtitwo.createstuffadditions.block.BrassCubeBlock;
import net.furtitwo.createstuffadditions.registry.BlockEntry;
import net.furtitwo.createstuffadditions.registry.ModRegistry;
import net.furtitwo.createstuffadditions.CreateSaMod;

/** Blocks of the mod. Registered eagerly when the class is loaded: call {@link #init()} from {@code onInitialize}. */
public class CreateSaModBlocks {
	public static final ModRegistry.Blocks REGISTRY = ModRegistry.createBlocks(CreateSaMod.MODID);
	public static final BlockEntry<Block> BRASS_CUBE = REGISTRY.register("brass_cube", BrassCubeBlock::new);
	// Start of user code block custom blocks
	// End of user code block custom blocks

	/** Forces class loading (registration). */
	public static void init() {
	}
}
