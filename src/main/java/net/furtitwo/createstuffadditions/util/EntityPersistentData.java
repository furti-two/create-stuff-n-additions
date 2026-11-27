package net.furtitwo.createstuffadditions.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import org.jetbrains.annotations.Nullable;

/**
 * PORT: alias of {@link PersistentData} (the single Fabric replacement of NeoForge getPersistentData()).
 * Kept because some converted units call {@code EntityPersistentData.get(entity)}; it registers nothing itself,
 * so both names read and write the same attachment. New code should use {@link PersistentData#of(Entity)}.
 */
public final class EntityPersistentData {
	private EntityPersistentData() {
	}

	public static void init() {
		PersistentData.init();
	}

	public static CompoundTag get(Entity entity) {
		return PersistentData.of(entity);
	}

	/** The entity's tag, or null if nothing was ever stored (does not create it). */
	@Nullable
	public static CompoundTag peek(Entity entity) {
		return entity.getAttached(PersistentData.TYPE);
	}
}
