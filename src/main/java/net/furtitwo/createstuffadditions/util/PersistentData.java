package net.furtitwo.createstuffadditions.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.furtitwo.createstuffadditions.CreateSaMod;

/**
 * Fabric replacement for NeoForge's {@code Entity#getPersistentData()}: replace {@code entity.getPersistentData()} by
 * {@code PersistentData.of(entity)}.
 * <p>
 * Backed by a persistent Fabric data attachment holding a mutable {@link CompoundTag}. Like NeoForge's persistent data, it is
 * saved with the entity, it is NOT synced to clients and it is NOT copied to the new player entity on death/respawn (NeoForge
 * only keeps the {@code PlayerPersisted} sub-tag, which the mod never used).
 * <p>
 * Saved data from a NeoForge world (stored under {@code NeoForgeData}) is not migrated.
 */
public final class PersistentData {
	// PORT-TODO: worlds converted from the NeoForge build lose the old "NeoForgeData" entity tags (drone/cube state, jetpack flag).
	public static final AttachmentType<CompoundTag> TYPE = AttachmentRegistry.<CompoundTag>builder()
			.persistent(CompoundTag.CODEC)
			.initializer(CompoundTag::new)
			.buildAndRegister(ResourceLocation.fromNamespaceAndPath(CreateSaMod.MODID, "persistent_data"));

	private PersistentData() {
	}

	/** Forces class loading (attachment registration); call from {@code onInitialize}. */
	public static void init() {
	}

	/** The entity's persistent tag, created on first access. Mutations are kept and saved with the entity. */
	public static CompoundTag of(Entity entity) {
		return entity.getAttachedOrCreate(TYPE);
	}
}
