package net.furtitwo.createstuffadditions.util.network;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.networking.v1.PacketSender;

import java.util.concurrent.CompletableFuture;

/**
 * Fabric replacement for the subset of NeoForge's {@code IPayloadContext} used by the mod's payload handlers
 * ({@code flow()}, {@code player()}, {@code enqueueWork(...)}, {@code connection().disconnect(...)}), so that the bodies of the
 * existing {@code handleData} methods compile unchanged: only the parameter type changes.
 * <p>
 * Fabric API (0.116, networking v1 4.3.1) already calls play payload handlers on the main thread (server thread for C2S, render
 * thread for S2C), so {@link #enqueueWork(Runnable)} runs the task immediately and returns an already completed future.
 */
public interface ModPayloadContext {
	/** {@link PacketFlow#SERVERBOUND} for a payload received by the server, {@link PacketFlow#CLIENTBOUND} on the client. */
	PacketFlow flow();

	/** The sending player on the server, the local player on the client. */
	Player player();

	/** Response sender of the connection the payload came from. */
	PacketSender responseSender();

	/** Same contract as NeoForge's {@code enqueueWork}: runs on the main thread, failures complete the future exceptionally. */
	default CompletableFuture<Void> enqueueWork(Runnable task) {
		try {
			task.run();
			return CompletableFuture.completedFuture(null);
		} catch (Throwable t) {
			return CompletableFuture.failedFuture(t);
		}
	}

	/** Minimal stand-in for {@code IPayloadContext.connection()}: only {@code disconnect(Component)} is used by the mod. */
	default Connection connection() {
		return reason -> responseSender().disconnect(reason);
	}

	@FunctionalInterface
	interface Connection {
		void disconnect(Component reason);
	}
}
