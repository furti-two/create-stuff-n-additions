package net.furtitwo.createstuffadditions.network.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.network.chat.Component;

import net.furtitwo.createstuffadditions.network.CreateSaModVariables.SavedDataSyncMessage;

/** Client receiver of the S2C SavedDataSyncMessage (CreateSaModVariables). Call {@link #init()} from the client entrypoint. */
@Environment(EnvType.CLIENT)
public final class SavedDataSyncClient {
	private SavedDataSyncClient() {
	}

	public static void init() {
		// Fabric API 0.116 (1.21.1): client global receivers run on the render thread.
		ClientPlayNetworking.registerGlobalReceiver(SavedDataSyncMessage.TYPE, (message, context) -> {
			try {
				SavedDataSyncMessage.applyClientSide(message, context.player().registryAccess());
			} catch (Exception e) {
				context.responseSender().disconnect(Component.literal(String.valueOf(e.getMessage())));
			}
		});
	}
}
