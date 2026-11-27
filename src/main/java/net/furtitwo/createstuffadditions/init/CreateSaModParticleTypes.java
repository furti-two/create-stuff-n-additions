package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;

import net.furtitwo.createstuffadditions.registry.ModRegistry;
import net.furtitwo.createstuffadditions.registry.RegistryEntry;
import net.furtitwo.createstuffadditions.CreateSaMod;

/**
 * Particle types (common side). Registered eagerly when the class is loaded: call {@link #init()} from {@code onInitialize}.
 * Client providers are registered with {@code ParticleFactoryRegistry} by the client unit.
 */
public class CreateSaModParticleTypes {
	public static final ModRegistry<ParticleType<?>> REGISTRY = ModRegistry.create(Registries.PARTICLE_TYPE, CreateSaMod.MODID);
	// SimpleParticleType's constructor is protected in vanilla (public via NeoForge AT): FabricParticleTypes.simple(false) is the Fabric equivalent.
	public static final RegistryEntry<ParticleType<?>, SimpleParticleType> WATER_CLOUD = REGISTRY.register("water_cloud", () -> FabricParticleTypes.simple(false));
	public static final RegistryEntry<ParticleType<?>, SimpleParticleType> STEAM_CLOUD = REGISTRY.register("steam_cloud", () -> FabricParticleTypes.simple(false));

	/** Forces class loading (registration). */
	public static void init() {
	}
}
