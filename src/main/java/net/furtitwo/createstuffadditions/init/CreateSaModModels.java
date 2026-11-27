package net.furtitwo.createstuffadditions.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

import net.furtitwo.createstuffadditions.client.model.*;

/** PORT: EntityRenderersEvent.RegisterLayerDefinitions -> EntityModelLayerRegistry, called from the ClientModInitializer. */
@Environment(EnvType.CLIENT)
public class CreateSaModModels {
	public static void registerLayerDefinitions() {
		EntityModelLayerRegistry.registerModelLayer(Modelnetherite_jetpack.LAYER_LOCATION, Modelnetherite_jetpack::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelbrass_drone.LAYER_LOCATION, Modelbrass_drone::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelfan_module.LAYER_LOCATION, Modelfan_module::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelbrass_cube.LAYER_LOCATION, Modelbrass_cube::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelandesite_exoskeleton.LAYER_LOCATION, Modelandesite_exoskeleton::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelcopper_jetpack.LAYER_LOCATION, Modelcopper_jetpack::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelbrass_emitter.LAYER_LOCATION, Modelbrass_emitter::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelbrass_jetpack.LAYER_LOCATION, Modelbrass_jetpack::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelnetherite_exoskeleton.LAYER_LOCATION, Modelnetherite_exoskeleton::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelbrass_exoskeleton.LAYER_LOCATION, Modelbrass_exoskeleton::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modeldrill_module.LAYER_LOCATION, Modeldrill_module::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelvault_module.LAYER_LOCATION, Modelvault_module::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelbrass_rover.LAYER_LOCATION, Modelbrass_rover::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelmagnet_module.LAYER_LOCATION, Modelmagnet_module::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelandesite_jetpack.LAYER_LOCATION, Modelandesite_jetpack::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(Modelcopper_exoskeleton.LAYER_LOCATION, Modelcopper_exoskeleton::createBodyLayer);
	}
}
