package net.furtitwo.createstuffadditions.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;

import net.minecraft.client.renderer.RenderType;

import net.furtitwo.createstuffadditions.init.CreateSaModBlocks;

/**
 * Block render layers. NeoForge read them from the {@code "render_type"} key of the block models
 * ({@code models/block/brass_cube.json}: {@code cutout_mipped}); Fabric ignores that key, so they are set here.
 * Call {@link #init()} from the client entry point.
 */
@Environment(EnvType.CLIENT)
public final class CreateSaModBlockRenderLayers {
	private CreateSaModBlockRenderLayers() {
	}

	public static void init() {
		BlockRenderLayerMap.INSTANCE.putBlock(CreateSaModBlocks.BRASS_CUBE.get(), RenderType.cutoutMipped());
	}
}
