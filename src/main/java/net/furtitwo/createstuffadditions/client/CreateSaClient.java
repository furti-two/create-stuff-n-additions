package net.furtitwo.createstuffadditions.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.furtitwo.createstuffadditions.client.equipment.CreateSAPartialModels;
import net.furtitwo.createstuffadditions.events.ClientEvents;

/**
 * Client setup of the powered equipment, item renderers and client events.
 * PORT: was the {@code @Mod(dist = Dist.CLIENT)} class; on Fabric it is called first from
 * {@link CreateSaClientFabric#onInitializeClient()}, which runs before the first resource reload (like Create's {@code CreateClient}).
 */
@Environment(EnvType.CLIENT)
public final class CreateSaClient {
	private CreateSaClient() {
	}

	public static void init() {
		// Partial models must be class-loaded before model loading so Flywheel bakes them.
		CreateSAPartialModels.init();
		ClientEvents.register();
		DisabledEnchantmentTooltip.register();
		GrapplinChainRenderer.register();
	}
}
