package net.furtitwo.createstuffadditions.network;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.furtitwo.createstuffadditions.util.PersistentData;

public class CreateSaModVariables {
	// PORT: the NeoForge ATTACHMENT_TYPES DeferredRegister was empty and is removed. Entity persistent data
	// (NeoForge getPersistentData) now lives in util.PersistentData (Fabric Data Attachment API).
	public static double db_y = 0;
	public static double db_z = 0;
	public static double db_x = 0;

	/**
	 * PORT: replaces the FMLCommonSetupEvent message registration and the @EventBusSubscriber handlers.
	 * Call once from the common entrypoint (onInitialize).
	 */
	public static void init() {
		PersistentData.init();
		// S2C only: the server pushes the saved data to clients. The client receiver is registered by
		// network.client.SavedDataSyncClient.init() from the client entrypoint.
		PayloadTypeRegistry.playS2C().register(SavedDataSyncMessage.TYPE, SavedDataSyncMessage.STREAM_CODEC);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> EventBusVariableHandlers.onPlayerLoggedIn(handler.getPlayer()));
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> EventBusVariableHandlers.onPlayerChangedDimension(player));
	}

	public static class EventBusVariableHandlers {
		/** PlayerEvent.PlayerLoggedInEvent -> ServerPlayConnectionEvents.JOIN. */
		public static void onPlayerLoggedIn(ServerPlayer player) {
			SavedData mapdata = MapVariables.get(player.level());
			SavedData worlddata = WorldVariables.get(player.level());
			if (mapdata != null)
				ServerPlayNetworking.send(player, new SavedDataSyncMessage(0, mapdata));
			if (worlddata != null)
				ServerPlayNetworking.send(player, new SavedDataSyncMessage(1, worlddata));
		}

		/** PlayerEvent.PlayerChangedDimensionEvent -> ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD. */
		public static void onPlayerChangedDimension(ServerPlayer player) {
			SavedData worlddata = WorldVariables.get(player.level());
			if (worlddata != null)
				ServerPlayNetworking.send(player, new SavedDataSyncMessage(1, worlddata));
		}
	}

	public static class WorldVariables extends SavedData {
		public static final String DATA_NAME = "create_sa_worldvars";

		public static WorldVariables load(CompoundTag tag, HolderLookup.Provider lookupProvider) {
			WorldVariables data = new WorldVariables();
			data.read(tag, lookupProvider);
			return data;
		}

		public void read(CompoundTag nbt, HolderLookup.Provider lookupProvider) {
		}

		@Override
		public CompoundTag save(CompoundTag nbt, HolderLookup.Provider lookupProvider) {
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof ServerLevel level) {
				SavedDataSyncMessage message = new SavedDataSyncMessage(1, this);
				for (ServerPlayer player : PlayerLookup.world(level))
					ServerPlayNetworking.send(player, message);
			}
		}

		static WorldVariables clientSide = new WorldVariables();

		public static WorldVariables get(LevelAccessor world) {
			if (world instanceof ServerLevel level) {
				return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(WorldVariables::new, WorldVariables::load, null), DATA_NAME); // PORT: null DataFixTypes is handled by Fabric API (PersistentStateManagerMixin)
			} else {
				return clientSide;
			}
		}
	}

	public static class MapVariables extends SavedData {
		public static final String DATA_NAME = "create_sa_mapvars";
		public boolean CsaFlying = false;
		public double brassJetpackMaxHeight = 28.0;
		public double andesiteJetpackMaxHeight = 18.0;
		public double copperJetpackMaxHeight = 18.0;
		public double netheriteJetpackMaxHeight = 28.0;
		public boolean enableAboveCloudEnchant = false;
		public double brassJetpackSpeed = 0.06;
		public double andesiteJetpackSpeed = 0.08;
		public double copperJetpackSpeed = 0.02;
		public double netheriteJetpackSpeed = 0.08;
		public double grapplinWhiskSpeed = 0.2;
		public double gadgetCapacity = 1600.0;
		public double smallTankCapacity = 800.0;
		public double mediumTankCapacity = 1600.0;
		public double largeTankCapacity = 3200.0;
		public boolean enableDiggingEnchant = true;
		public boolean enableImpactEnchant = true;
		public boolean enableGravityGunEnchant = true;
		public boolean enableHellfireEnchant = true;
		public boolean enableDrillDroneModule = true;
		public boolean enableFanDroneModule = true;
		public boolean enableMagnetDroneModule = true;
		public boolean enableVaultDroneModule = true;
		public boolean MagnetModuleBlockLimitation = false;
		public boolean enableChunkEaterEnchant = false;

		public static MapVariables load(CompoundTag tag, HolderLookup.Provider lookupProvider) {
			MapVariables data = new MapVariables();
			data.read(tag, lookupProvider);
			return data;
		}

		public void read(CompoundTag nbt, HolderLookup.Provider lookupProvider) {
			CsaFlying = nbt.getBoolean("CsaFlying");
			brassJetpackMaxHeight = nbt.getDouble("brassJetpackMaxHeight");
			andesiteJetpackMaxHeight = nbt.getDouble("andesiteJetpackMaxHeight");
			copperJetpackMaxHeight = nbt.getDouble("copperJetpackMaxHeight");
			netheriteJetpackMaxHeight = nbt.getDouble("netheriteJetpackMaxHeight");
			enableAboveCloudEnchant = nbt.getBoolean("enableAboveCloudEnchant");
			brassJetpackSpeed = nbt.getDouble("brassJetpackSpeed");
			andesiteJetpackSpeed = nbt.getDouble("andesiteJetpackSpeed");
			copperJetpackSpeed = nbt.getDouble("copperJetpackSpeed");
			netheriteJetpackSpeed = nbt.getDouble("netheriteJetpackSpeed");
			grapplinWhiskSpeed = nbt.getDouble("grapplinWhiskSpeed");
			gadgetCapacity = nbt.getDouble("gadgetCapacity");
			smallTankCapacity = nbt.getDouble("smallTankCapacity");
			mediumTankCapacity = nbt.getDouble("mediumTankCapacity");
			largeTankCapacity = nbt.getDouble("largeTankCapacity");
			enableDiggingEnchant = nbt.getBoolean("enableDiggingEnchant");
			enableImpactEnchant = nbt.getBoolean("enableImpactEnchant");
			enableGravityGunEnchant = nbt.getBoolean("enableGravityGunEnchant");
			enableHellfireEnchant = nbt.getBoolean("enableHellfireEnchant");
			enableDrillDroneModule = nbt.getBoolean("enableDrillDroneModule");
			enableFanDroneModule = nbt.getBoolean("enableFanDroneModule");
			enableMagnetDroneModule = nbt.getBoolean("enableMagnetDroneModule");
			enableVaultDroneModule = nbt.getBoolean("enableVaultDroneModule");
			MagnetModuleBlockLimitation = nbt.getBoolean("MagnetModuleBlockLimitation");
			enableChunkEaterEnchant = nbt.getBoolean("enableChunkEaterEnchant");
		}

		@Override
		public CompoundTag save(CompoundTag nbt, HolderLookup.Provider lookupProvider) {
			nbt.putBoolean("CsaFlying", CsaFlying);
			nbt.putDouble("brassJetpackMaxHeight", brassJetpackMaxHeight);
			nbt.putDouble("andesiteJetpackMaxHeight", andesiteJetpackMaxHeight);
			nbt.putDouble("copperJetpackMaxHeight", copperJetpackMaxHeight);
			nbt.putDouble("netheriteJetpackMaxHeight", netheriteJetpackMaxHeight);
			nbt.putBoolean("enableAboveCloudEnchant", enableAboveCloudEnchant);
			nbt.putDouble("brassJetpackSpeed", brassJetpackSpeed);
			nbt.putDouble("andesiteJetpackSpeed", andesiteJetpackSpeed);
			nbt.putDouble("copperJetpackSpeed", copperJetpackSpeed);
			nbt.putDouble("netheriteJetpackSpeed", netheriteJetpackSpeed);
			nbt.putDouble("grapplinWhiskSpeed", grapplinWhiskSpeed);
			nbt.putDouble("gadgetCapacity", gadgetCapacity);
			nbt.putDouble("smallTankCapacity", smallTankCapacity);
			nbt.putDouble("mediumTankCapacity", mediumTankCapacity);
			nbt.putDouble("largeTankCapacity", largeTankCapacity);
			nbt.putBoolean("enableDiggingEnchant", enableDiggingEnchant);
			nbt.putBoolean("enableImpactEnchant", enableImpactEnchant);
			nbt.putBoolean("enableGravityGunEnchant", enableGravityGunEnchant);
			nbt.putBoolean("enableHellfireEnchant", enableHellfireEnchant);
			nbt.putBoolean("enableDrillDroneModule", enableDrillDroneModule);
			nbt.putBoolean("enableFanDroneModule", enableFanDroneModule);
			nbt.putBoolean("enableMagnetDroneModule", enableMagnetDroneModule);
			nbt.putBoolean("enableVaultDroneModule", enableVaultDroneModule);
			nbt.putBoolean("MagnetModuleBlockLimitation", MagnetModuleBlockLimitation);
			nbt.putBoolean("enableChunkEaterEnchant", enableChunkEaterEnchant);
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof Level level && !world.isClientSide() && level.getServer() != null) {
				SavedDataSyncMessage message = new SavedDataSyncMessage(0, this);
				for (ServerPlayer player : PlayerLookup.all(level.getServer()))
					ServerPlayNetworking.send(player, message);
			}
		}

		static MapVariables clientSide = new MapVariables();

		public static MapVariables get(LevelAccessor world) {
			if (world instanceof ServerLevelAccessor serverLevelAcc) {
				return serverLevelAcc.getLevel().getServer().getLevel(Level.OVERWORLD).getDataStorage().computeIfAbsent(new SavedData.Factory<>(MapVariables::new, MapVariables::load, null), DATA_NAME); // PORT: null DataFixTypes is handled by Fabric API (PersistentStateManagerMixin)
			} else {
				return clientSide;
			}
		}
	}

	/** Saved data sync, S2C only (server -> client). */
	public record SavedDataSyncMessage(int dataType, SavedData data) implements CustomPacketPayload {
		public static final Type<SavedDataSyncMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateSaMod.MODID, "saved_data_sync"));
		public static final StreamCodec<RegistryFriendlyByteBuf, SavedDataSyncMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, SavedDataSyncMessage message) -> {
			buffer.writeInt(message.dataType);
			if (message.data != null)
				buffer.writeNbt(message.data.save(new CompoundTag(), buffer.registryAccess()));
		}, (RegistryFriendlyByteBuf buffer) -> {
			int dataType = buffer.readInt();
			CompoundTag nbt = buffer.readNbt();
			SavedData data = null;
			if (nbt != null) {
				data = dataType == 0 ? new MapVariables() : new WorldVariables();
				if (data instanceof MapVariables mapVariables)
					mapVariables.read(nbt, buffer.registryAccess());
				else if (data instanceof WorldVariables worldVariables)
					worldVariables.read(nbt, buffer.registryAccess());
			}
			return new SavedDataSyncMessage(dataType, data);
		});

		@Override
		public Type<SavedDataSyncMessage> type() {
			return TYPE;
		}

		/**
		 * Client side of the sync: copies the received data into the client copies. Called by the client receiver
		 * (Fabric API 0.116 on 1.21.1 runs it on the render thread, so no enqueueWork is needed). Free of client-only classes.
		 */
		public static void applyClientSide(final SavedDataSyncMessage message, final HolderLookup.Provider registries) {
			if (message.data == null)
				return;
			if (message.dataType == 0)
				MapVariables.clientSide.read(message.data.save(new CompoundTag(), registries), registries);
			else
				WorldVariables.clientSide.read(message.data.save(new CompoundTag(), registries), registries);
		}
	}
}
