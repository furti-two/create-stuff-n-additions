package net.furtitwo.createstuffadditions.init;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;

import net.neoforged.fml.config.ModConfig;

import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.furtitwo.createstuffadditions.CreateSaMod;

/**
 * Config registration through Forge Config API Port (exposes NeoForge's {@code ModConfigSpec}/{@code ModConfig} on Fabric).
 * NeoForge registered it in {@code FMLConstructModEvent}; on Fabric call {@link #register()} first thing in {@code onInitialize}.
 * Same file name and type as before: {@code config/create-stuff-additions.toml}, COMMON.
 */
public class CreateSaModConfigs {
	private static boolean registered = false;

	public static void register() {
		if (registered)
			return;
		registered = true;
		NeoForgeConfigRegistry.INSTANCE.register(CreateSaMod.MODID, ModConfig.Type.COMMON, CreateSaConfigConfiguration.SPEC, "create-stuff-additions.toml");
	}
}
