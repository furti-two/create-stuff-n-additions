package net.furtitwo.createstuffadditions.entity;

import net.fabricmc.fabric.api.lookup.v1.entity.EntityApiLookup;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

import net.furtitwo.createstuffadditions.CreateSaMod;

/**
 * Fabric Transfer API exposure of the drone module inventories (NeoForge registered them on {@code Capabilities.ItemHandler.ENTITY}).
 * Fabric API has no standard entity item lookup, so this is a mod lookup that other mods can query with
 * {@code EntityApiLookup.get(create_sa:entity_item_storage, Storage.class, Void.class)}.
 * PORT-TODO: NeoForge's entity item capability was a shared standard; no Fabric mod queries this lookup out of the box.
 */
public final class ModuleItemStorage {
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static final EntityApiLookup<Storage<ItemVariant>, Void> ENTITY = EntityApiLookup.get(
			ResourceLocation.fromNamespaceAndPath(CreateSaMod.MODID, "entity_item_storage"), (Class<Storage<ItemVariant>>) (Class) Storage.class, Void.class);

	private ModuleItemStorage() {
	}

	public static void register(EntityType<?>... types) {
		ENTITY.registerForTypes((entity, context) -> entity instanceof ModuleInventoryHolder holder ? InventoryStorage.of(holder.getCombinedInventory(), null) : null, types);
	}
}
