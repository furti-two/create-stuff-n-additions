package net.furtitwo.createstuffadditions.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Fabric client entry point (replaces {@link CreateSaClient}, {@code @Mod(dist = Dist.CLIENT)}).
 * <p>
 * Expected content once ported: {@code CreateSAPartialModels.init()} first (before the first resource reload), then entity renderers,
 * layer definitions, particle providers, menu screens, key mappings, client payload receivers, client events and item renderers.
 */
@Environment(EnvType.CLIENT)
public class CreateSaClientFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// PORT-TODO: filled by the unit conversions (U7/U8).
	}
}
