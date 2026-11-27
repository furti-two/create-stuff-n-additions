package net.furtitwo.createstuffadditions;

import net.fabricmc.api.ModInitializer;

/**
 * Fabric common entry point (replaces the {@code @Mod} constructor of {@link CreateSaMod}).
 * <p>
 * Expected order once the units are ported (forces class loading of the static registries):
 * <ol>
 *     <li>config: {@code NeoForgeConfigRegistry.INSTANCE.register(MODID, ModConfig.Type.COMMON, SPEC, "create-stuff-additions.toml")}</li>
 *     <li>sounds, CSAArmorMaterials (before items: items reference the {@code Holder<ArmorMaterial>}), blocks, items, entities,
 *     creative tabs, attachments, menus, particle types</li>
 *     <li>payload types ({@code PayloadTypeRegistry}) + server receivers, server tick work queue, events</li>
 * </ol>
 */
public class CreateSaModFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		// PORT-TODO: filled by the unit conversions (U1 bootstrap first).
	}
}
