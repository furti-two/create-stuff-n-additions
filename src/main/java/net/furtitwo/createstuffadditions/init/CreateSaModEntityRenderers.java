package net.furtitwo.createstuffadditions.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.furtitwo.createstuffadditions.client.renderer.entity.VaultModuleRenderer;
import net.furtitwo.createstuffadditions.client.renderer.entity.MagnetModuleRenderer;
import net.furtitwo.createstuffadditions.client.renderer.entity.LiftedBlockRenderer;
import net.furtitwo.createstuffadditions.client.renderer.entity.FanModuleRenderer;
import net.furtitwo.createstuffadditions.client.renderer.entity.DrillModuleRenderer;
import net.furtitwo.createstuffadditions.client.renderer.entity.BrassDroneRenderer;
import net.furtitwo.createstuffadditions.client.renderer.entity.BrassCubeRRenderer;

/** PORT: EntityRenderersEvent.RegisterRenderers -> EntityRendererRegistry, called from the ClientModInitializer. */
@Environment(EnvType.CLIENT)
public class CreateSaModEntityRenderers {
	public static void registerEntityRenderers() {
		EntityRendererRegistry.register(CreateSaModEntities.BRASS_DRONE.get(), BrassDroneRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.DRILL_MODULE.get(), DrillModuleRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.MAGNET_MODULE.get(), MagnetModuleRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.FAN_MODULE.get(), FanModuleRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.VAULT_MODULE.get(), VaultModuleRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.BRASS_CUBE_R.get(), BrassCubeRRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.FLAMETHROWER_PR.get(), ThrownItemRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.FLAMETHROWER_PR_2.get(), ThrownItemRenderer::new);
		EntityRendererRegistry.register(CreateSaModEntities.LIFTED_BLOCK.get(), LiftedBlockRenderer::new);
	}
}
