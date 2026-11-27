package net.furtitwo.createstuffadditions.util.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Fabric replacement for NeoForge's {@code IPayloadHandler<T>} (see {@link ModPayloadContext}). */
@FunctionalInterface
public interface ModPayloadHandler<T extends CustomPacketPayload> {
	void handle(T payload, ModPayloadContext context);
}
