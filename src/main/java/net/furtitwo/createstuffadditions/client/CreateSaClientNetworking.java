package net.furtitwo.createstuffadditions.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketSender;

import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.furtitwo.createstuffadditions.util.network.ModPayloadContext;

/**
 * Client half of {@link CreateSaMod#addNetworkMessage}: registers a client receiver for every bidirectional message
 * (NeoForge {@code playBidirectional} did both sides). Call {@link #init()} from the client entry point.
 */
@Environment(EnvType.CLIENT)
public final class CreateSaClientNetworking {
	private CreateSaClientNetworking() {
	}

	public static void init() {
		CreateSaMod.setClientRegistrar(message -> registerReceiver(message));
	}

	private static <T extends CustomPacketPayload> void registerReceiver(CreateSaMod.NetworkMessage<T> message) {
		ClientPlayNetworking.registerGlobalReceiver(message.type(), (payload, context) -> message.handler().handle(payload, new ModPayloadContext() {
			@Override
			public PacketFlow flow() {
				return PacketFlow.CLIENTBOUND;
			}

			@Override
			public Player player() {
				return context.player();
			}

			@Override
			public PacketSender responseSender() {
				return context.responseSender();
			}
		}));
	}
}
