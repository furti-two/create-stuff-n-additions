package net.furtitwo.createstuffadditions.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.furtitwo.createstuffadditions.init.CreateSaModEntityRenderers;
import net.furtitwo.createstuffadditions.init.CreateSaModKeyMappings;
import net.furtitwo.createstuffadditions.init.CreateSaModMenusClient;
import net.furtitwo.createstuffadditions.init.CreateSaModModels;
import net.furtitwo.createstuffadditions.init.CreateSaModParticles;
import net.furtitwo.createstuffadditions.init.CreateSaModScreens;
import net.furtitwo.createstuffadditions.network.client.SavedDataSyncClient;

/**
 * Fabric client entry point (replaces {@link CreateSaClient}, {@code @Mod(dist = Dist.CLIENT)}).
 * Fabric runs the "main" entry point before this one, so every registry and payload type already exists.
 */
@Environment(EnvType.CLIENT)
public class CreateSaClientFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// First: partial models (before the first resource reload), client events, armor renderers and the
		// BuiltinItemRendererRegistry renderers of BLOCK_PICKER, GRAPPLIN_WHISK and PORTABLE_DRILL (done in ClientEvents.register,
		// so they are not registered a second time here: BuiltinItemRendererRegistry throws on duplicates).
		CreateSaClient.init();

		CreateSaModBlockRenderLayers.init(); // brass_cube -> cutoutMipped (was render_type in the model json)
		CreateSaModModels.registerLayerDefinitions();
		CreateSaModEntityRenderers.registerEntityRenderers();
		CreateSaModParticles.registerParticles();
		CreateSaModScreens.clientLoad();
		CreateSaModKeyMappings.registerKeyMappings();

		// Client receivers
		CreateSaClientNetworking.init(); // messages added through CreateSaMod.addNetworkMessage
		CreateSaModMenusClient.init(); // GuiSyncMessage
		SavedDataSyncClient.init(); // SavedDataSyncMessage
	}
}
