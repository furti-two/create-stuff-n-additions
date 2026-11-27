package net.furtitwo.createstuffadditions.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * PORT: replaces NeoForge's {@code Item.TooltipContext.level()} (a NeoForge addition, absent from vanilla/Fabric).
 * Tooltips are built on the client, so the client level is returned there; null on a dedicated server.
 * The client class is only touched through the nested holder, so the dedicated server never loads it.
 */
public final class TooltipContextLevel {
	private TooltipContextLevel() {
	}

	@Nullable
	public static Level of(Item.TooltipContext context) {
		if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT)
			return null;
		return Client.level();
	}

	private static final class Client {
		static Level level() {
			return Minecraft.getInstance().level;
		}
	}
}
