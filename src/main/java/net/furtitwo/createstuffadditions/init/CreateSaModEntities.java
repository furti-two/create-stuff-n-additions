/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.Registries;

import net.furtitwo.createstuffadditions.registry.RegistryEntry;
import net.furtitwo.createstuffadditions.registry.ModRegistry;
import net.furtitwo.createstuffadditions.entity.VaultModuleEntity;
import net.furtitwo.createstuffadditions.entity.ModuleItemStorage;
import net.furtitwo.createstuffadditions.entity.MagnetModuleEntity;
import net.furtitwo.createstuffadditions.entity.LiftedBlockEntity;
import net.furtitwo.createstuffadditions.entity.FlamethrowerPrEntity;
import net.furtitwo.createstuffadditions.entity.FlamethrowerPr2Entity;
import net.furtitwo.createstuffadditions.entity.FanModuleEntity;
import net.furtitwo.createstuffadditions.entity.DrillModuleEntity;
import net.furtitwo.createstuffadditions.entity.BrassDroneEntity;
import net.furtitwo.createstuffadditions.entity.BrassCubeREntity;
import net.furtitwo.createstuffadditions.CreateSaMod;

/**
 * Entity types. Registration is eager (see {@link ModRegistry}): call {@link #init()} from {@code ModInitializer.onInitialize}.
 * <p>
 * PORT: NeoForge's {@code setShouldReceiveVelocityUpdates(true)} was dropped: it only forces the value vanilla already uses
 * for every modded type ({@code EntityType.trackDeltas()} is true except for a few vanilla types).
 * {@code setTrackingRange} / {@code setUpdateInterval} are the vanilla {@code clientTrackingRange} / {@code updateInterval}.
 */
public class CreateSaModEntities {
	public static final ModRegistry<EntityType<?>> REGISTRY = ModRegistry.create(Registries.ENTITY_TYPE, CreateSaMod.MODID);
	public static final RegistryEntry<EntityType<?>, EntityType<BrassDroneEntity>> BRASS_DRONE = register("brass_drone",
			EntityType.Builder.<BrassDroneEntity>of(BrassDroneEntity::new, MobCategory.MONSTER).clientTrackingRange(64).updateInterval(3)

					.sized(0.8f, 0.5f));
	public static final RegistryEntry<EntityType<?>, EntityType<DrillModuleEntity>> DRILL_MODULE = register("drill_module",
			EntityType.Builder.<DrillModuleEntity>of(DrillModuleEntity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryEntry<EntityType<?>, EntityType<MagnetModuleEntity>> MAGNET_MODULE = register("magnet_module",
			EntityType.Builder.<MagnetModuleEntity>of(MagnetModuleEntity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryEntry<EntityType<?>, EntityType<FanModuleEntity>> FAN_MODULE = register("fan_module",
			EntityType.Builder.<FanModuleEntity>of(FanModuleEntity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryEntry<EntityType<?>, EntityType<VaultModuleEntity>> VAULT_MODULE = register("vault_module",
			EntityType.Builder.<VaultModuleEntity>of(VaultModuleEntity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryEntry<EntityType<?>, EntityType<BrassCubeREntity>> BRASS_CUBE_R = register("brass_cube_r",
			EntityType.Builder.<BrassCubeREntity>of(BrassCubeREntity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(3).fireImmune().sized(1f, 1f));
	public static final RegistryEntry<EntityType<?>, EntityType<FlamethrowerPrEntity>> FLAMETHROWER_PR = register("flamethrower_pr",
			EntityType.Builder.<FlamethrowerPrEntity>of(FlamethrowerPrEntity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(1).sized(0.5f, 0.5f));
	public static final RegistryEntry<EntityType<?>, EntityType<FlamethrowerPr2Entity>> FLAMETHROWER_PR_2 = register("flamethrower_pr_2",
			EntityType.Builder.<FlamethrowerPr2Entity>of(FlamethrowerPr2Entity::new, MobCategory.MISC).clientTrackingRange(64).updateInterval(1).sized(0.5f, 0.5f));
	public static final RegistryEntry<EntityType<?>, EntityType<LiftedBlockEntity>> LIFTED_BLOCK = register("lifted_block",
			EntityType.Builder.<LiftedBlockEntity>of(LiftedBlockEntity::new, MobCategory.MONSTER).clientTrackingRange(64).updateInterval(3).fireImmune().sized(0.9f, 0.9f));

	// Start of user code block custom entities
	// End of user code block custom entities
	private static <T extends Entity> RegistryEntry<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

	/**
	 * Call from {@code ModInitializer.onInitialize} (after items / blocks): loads this class (registers the entity types),
	 * then registers the default attributes (was {@code EntityAttributeCreationEvent}) and the module inventories (was
	 * {@code RegisterCapabilitiesEvent} + {@code Capabilities.ItemHandler.ENTITY}).
	 * The NeoForge {@code RegisterSpawnPlacementsEvent} handlers were all empty: nothing to register.
	 */
	public static void init() {
		registerAttributes();
		registerCapabilities();
	}

	private static void registerCapabilities() {
		ModuleItemStorage.register(DRILL_MODULE.get(), MAGNET_MODULE.get(), FAN_MODULE.get(), VAULT_MODULE.get());
	}

	private static void registerAttributes() {
		FabricDefaultAttributeRegistry.register(BRASS_DRONE.get(), BrassDroneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DRILL_MODULE.get(), DrillModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MAGNET_MODULE.get(), MagnetModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(FAN_MODULE.get(), FanModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VAULT_MODULE.get(), VaultModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(BRASS_CUBE_R.get(), BrassCubeREntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LIFTED_BLOCK.get(), LiftedBlockEntity.createAttributes());
	}
}
