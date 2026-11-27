package net.furtitwo.createstuffadditions.init;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;

import net.furtitwo.createstuffadditions.registry.ModRegistry;
import net.furtitwo.createstuffadditions.registry.RegistryEntry;
import net.furtitwo.createstuffadditions.CreateSaMod;

/** Sound events. Registered eagerly when the class is loaded: call {@link #init()} from {@code onInitialize}. */
public class CreateSaModSounds {
	public static final ModRegistry<SoundEvent> REGISTRY = ModRegistry.create(Registries.SOUND_EVENT, CreateSaMod.MODID);
	public static final RegistryEntry<SoundEvent, SoundEvent> STEAM_NOISE = REGISTRY.register("steam_noise", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("create_sa", "steam_noise")));
	public static final RegistryEntry<SoundEvent, SoundEvent> COGS_SOUND = REGISTRY.register("cogs_sound", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("create_sa", "cogs_sound")));

	/** Forces class loading (registration). */
	public static void init() {
	}
}
