package net.furtitwo.createstuffadditions;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.util.Tuple;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import net.furtitwo.createstuffadditions.util.network.ModPayloadContext;
import net.furtitwo.createstuffadditions.util.network.ModPayloadHandler;

import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Shared constants and services of the mod (logger, network messages, delayed server work, current server).
 * <p>
 * Fabric port: this is no longer the {@code @Mod} class. The entry point is {@link CreateSaModFabric}, which must call
 * {@link #init()} first, then class-load the registries (see its Javadoc).
 */
public class CreateSaMod {
	public static final Logger LOGGER = LogManager.getLogger(CreateSaMod.class);
	public static final String MODID = "create_sa";

	private static boolean initialized = false;
	@Nullable
	private static MinecraftServer currentServer;

	/**
	 * Replaces the body of the NeoForge {@code @Mod} constructor that is not registry related: registers the server tick
	 * (work queue) and remembers the running server. Registries are class-loaded by {@link CreateSaModFabric}.
	 */
	public static void init() {
		if (initialized)
			return;
		initialized = true;
		// Start of user code block mod init
		// End of user code block mod init
		ServerTickEvents.END_SERVER_TICK.register(CreateSaMod::tick);
		ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			if (currentServer == server)
				currentServer = null;
			workQueue.clear();
		});
	}

	/** Replacement for {@code ServerLifecycleHooks.getCurrentServer()}: the running logical server, or {@code null}. */
	@Nullable
	public static MinecraftServer getCurrentServer() {
		return currentServer;
	}

	// Start of user code block mod methods
	// End of user code block mod methods

	// ---- Networking ----
	// NeoForge: messages were collected here and registered with PayloadRegistrar.playBidirectional during
	// RegisterPayloadHandlersEvent. Fabric: the payload type is registered at once in both directions (PayloadTypeRegistry),
	// the server receiver too; client receivers are registered by client.CreateSaClientNetworking (client entry point), which
	// also catches messages added later through clientRegistrar.
	private static final Map<CustomPacketPayload.Type<?>, NetworkMessage<?>> MESSAGES = new LinkedHashMap<>();
	@Nullable
	private static Consumer<NetworkMessage<?>> clientRegistrar;

	public record NetworkMessage<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> reader, ModPayloadHandler<T> handler) {
	}

	/**
	 * Registers a bidirectional play payload. Must be called during {@code onInitialize} (Fabric requires payload types to be
	 * registered before any connection is made). The handler runs on the main thread of the receiving side.
	 */
	@SuppressWarnings("unchecked")
	public static synchronized <T extends CustomPacketPayload> void addNetworkMessage(CustomPacketPayload.Type<T> id, StreamCodec<? extends FriendlyByteBuf, T> reader, ModPayloadHandler<T> handler) {
		if (MESSAGES.containsKey(id))
			throw new IllegalStateException("Network message " + id.id() + " is already registered");
		// The mod's codecs are written against RegistryFriendlyByteBuf or FriendlyByteBuf: both accept a RegistryFriendlyByteBuf.
		StreamCodec<RegistryFriendlyByteBuf, T> codec = (StreamCodec<RegistryFriendlyByteBuf, T>) (StreamCodec<?, T>) reader;
		NetworkMessage<T> message = new NetworkMessage<>(id, codec, handler);
		MESSAGES.put(id, message);
		PayloadTypeRegistry.playC2S().register(id, codec);
		PayloadTypeRegistry.playS2C().register(id, codec);
		ServerPlayNetworking.registerGlobalReceiver(id, (payload, context) -> handler.handle(payload, new ModPayloadContext() {
			@Override
			public PacketFlow flow() {
				return PacketFlow.SERVERBOUND;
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
		if (clientRegistrar != null)
			clientRegistrar.accept(message);
	}

	/** Every registered message, in registration order. Used by the client receiver registration. */
	public static synchronized Collection<NetworkMessage<?>> getNetworkMessages() {
		return Collections.unmodifiableCollection(new ArrayList<>(MESSAGES.values()));
	}

	/** Called once by the client networking setup so that messages added afterwards also get a client receiver. */
	public static synchronized void setClientRegistrar(Consumer<NetworkMessage<?>> registrar) {
		clientRegistrar = registrar;
		MESSAGES.values().forEach(registrar);
	}

	// ---- Delayed server work ----
	private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

	/** Runs {@code action} on the server thread after {@code tick} server ticks. Ignored when not called from the server thread. */
	public static void queueServerWork(int tick, Runnable action) {
		// NeoForge: Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER
		MinecraftServer server = currentServer;
		if (server != null && server.isSameThread())
			workQueue.add(new Tuple<>(action, tick));
	}

	private static void tick(MinecraftServer server) {
		List<Tuple<Runnable, Integer>> actions = new ArrayList<>();
		workQueue.forEach(work -> {
			work.setB(work.getB() - 1);
			if (work.getB() == 0)
				actions.add(work);
		});
		actions.forEach(e -> e.getA().run());
		workQueue.removeAll(actions);
	}
}
