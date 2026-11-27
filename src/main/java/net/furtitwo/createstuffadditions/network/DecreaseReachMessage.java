
package net.furtitwo.createstuffadditions.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.furtitwo.createstuffadditions.logic.control.KeyActions;
import net.furtitwo.createstuffadditions.CreateSaMod;

/** Key message, C2S only (client -> server). */
public record DecreaseReachMessage(int eventType, int pressedms) implements CustomPacketPayload {
	public static final Type<DecreaseReachMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateSaMod.MODID, "key_decrease_reach"));
	public static final StreamCodec<RegistryFriendlyByteBuf, DecreaseReachMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, DecreaseReachMessage message) -> {
		buffer.writeInt(message.eventType);
		buffer.writeInt(message.pressedms);
	}, (RegistryFriendlyByteBuf buffer) -> new DecreaseReachMessage(buffer.readInt(), buffer.readInt()));

	@Override
	public Type<DecreaseReachMessage> type() {
		return TYPE;
	}

	/** Fabric API 0.116 (1.21.1): global receivers run on the server thread, so no enqueueWork is needed. */
	public static void handleData(final DecreaseReachMessage message, final ServerPlayNetworking.Context context) {
		try {
			pressAction(context.player(), message.eventType, message.pressedms);
		} catch (Exception e) {
			context.responseSender().disconnect(Component.literal(String.valueOf(e.getMessage())));
		}
	}

	public static void pressAction(Player entity, int type, int pressedms) {
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(entity.blockPosition()))
			return;
		if (type == 0) {

			KeyActions.onReachKey(entity, false);
		}
	}

	/** PORT: replaces the FMLCommonSetupEvent auto-registration. Call from the common entrypoint (onInitialize). */
	public static void register() {
		PayloadTypeRegistry.playC2S().register(TYPE, STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TYPE, DecreaseReachMessage::handleData);
	}
}
