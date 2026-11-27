/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.registries.Registries;

import net.furtitwo.createstuffadditions.world.inventory.VaultModuleGUIMenu;
import net.furtitwo.createstuffadditions.world.inventory.ModuleMenuData;
import net.furtitwo.createstuffadditions.world.inventory.BrassDroneGUIMenu;
import net.furtitwo.createstuffadditions.registry.RegistryEntry;
import net.furtitwo.createstuffadditions.registry.ModRegistry;
import net.furtitwo.createstuffadditions.CreateSaMod;

import org.jetbrains.annotations.Nullable;

/**
 * Menu types (Fabric {@link ExtendedScreenHandlerType} with {@link ModuleMenuData}, was {@code IMenuTypeExtension.create})
 * and the GUI text sync payload. Call {@link #init()} from {@code ModInitializer.onInitialize} and
 * {@link CreateSaModMenusClient#init()} from {@code ClientModInitializer.onInitializeClient}.
 */
public class CreateSaModMenus {
	public static final ModRegistry<MenuType<?>> REGISTRY = ModRegistry.create(Registries.MENU, CreateSaMod.MODID);
	public static final RegistryEntry<MenuType<?>, MenuType<BrassDroneGUIMenu>> BRASS_DRONE_GUI = REGISTRY.register("brass_drone_gui",
			() -> new ExtendedScreenHandlerType<>(BrassDroneGUIMenu::new, ModuleMenuData.STREAM_CODEC));
	public static final RegistryEntry<MenuType<?>, MenuType<VaultModuleGUIMenu>> VAULT_MODULE_GUI = REGISTRY.register("vault_module_gui",
			() -> new ExtendedScreenHandlerType<>(VaultModuleGUIMenu::new, ModuleMenuData.STREAM_CODEC));

	/** Server kept for {@link #setText} with no player (was {@code PacketDistributor.sendToAllPlayers}, which used ServerLifecycleHooks). */
	@Nullable
	private static MinecraftServer currentServer;

	public static void setText(String boxname, String value, @Nullable ServerPlayer player) {
		if (player != null) {
			ServerPlayNetworking.send(player, new GuiSyncMessage(boxname, value));
		} else if (currentServer != null) {
			for (ServerPlayer target : PlayerLookup.all(currentServer))
				ServerPlayNetworking.send(target, new GuiSyncMessage(boxname, value));
		}
	}

	public static record GuiSyncMessage(String editbox, String value) implements CustomPacketPayload {
		public static final Type<GuiSyncMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateSaMod.MODID, "gui_sync"));
		public static final StreamCodec<RegistryFriendlyByteBuf, GuiSyncMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, GuiSyncMessage message) -> {
			ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, Component.literal(message.editbox));
			ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, Component.literal(message.value));
		}, (RegistryFriendlyByteBuf buffer) -> {
			String editbox = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer).getString();
			String value = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer).getString();
			return new GuiSyncMessage(editbox, value);
		});

		@Override
		public Type<GuiSyncMessage> type() {
			return TYPE;
		}
	}

	/**
	 * Common init (was the {@code FMLCommonSetupEvent} listener + {@code DeferredRegister.register}): loads this class
	 * (registers the menu types) and the clientbound payload type. The NeoForge build registered it bidirectional but only
	 * handled it client side, so only the S2C direction is registered; the client receiver is in {@link CreateSaModMenusClient}.
	 */
	public static void init() {
		PayloadTypeRegistry.playS2C().register(GuiSyncMessage.TYPE, GuiSyncMessage.STREAM_CODEC);
		ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
	}
}
