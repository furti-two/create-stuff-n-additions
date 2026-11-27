package net.furtitwo.createstuffadditions.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;

import net.furtitwo.createstuffadditions.client.particle.WaterCloudParticle;
import net.furtitwo.createstuffadditions.client.particle.SteamCloudParticle;

/** PORT: RegisterParticleProvidersEvent.registerSpriteSet -> ParticleFactoryRegistry, called from the ClientModInitializer. */
@Environment(EnvType.CLIENT)
public class CreateSaModParticles {
	public static void registerParticles() {
		ParticleFactoryRegistry.getInstance().register(CreateSaModParticleTypes.WATER_CLOUD.get(), WaterCloudParticle::provider);
		ParticleFactoryRegistry.getInstance().register(CreateSaModParticleTypes.STEAM_CLOUD.get(), SteamCloudParticle::provider);
	}
}
