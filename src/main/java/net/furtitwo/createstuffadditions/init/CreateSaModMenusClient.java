package net.furtitwo.createstuffadditions.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.network.chat.Component;

import net.furtitwo.createstuffadditions.init.CreateSaModMenus.GuiSyncMessage;

/**
 * Client side of {@link CreateSaModMenus}: receiver of {@link GuiSyncMessage} (was {@code GuiSyncMessage.handleData} with
 * {@code context.enqueueWork}). Fabric API 0.116 runs {@code ClientPlayNetworking} play payload handlers on the client
 * thread, so no {@code client.execute} is needed. Call {@link #init()} from {@code ClientModInitializer.onInitializeClient}.
 */
@Environment(EnvType.CLIENT)
public final class CreateSaModMenusClient {
	private CreateSaModMenusClient() {
	}

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(GuiSyncMessage.TYPE, (message, context) -> {
			try {
				CreateSaModScreens.handleTextBoxMessage(message);
			} catch (RuntimeException e) {
				context.client().getConnection().getConnection().disconnect(Component.literal(String.valueOf(e.getMessage())));
			}
		});
	}
}
