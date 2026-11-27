package net.furtitwo.createstuffadditions.entity;

import net.furtitwo.createstuffadditions.world.inventory.EntityModuleContainer;

/**
 * Drone module entity exposing its combined inventory (storage, then hands, then armor). Replaces the NeoForge
 * {@code Capabilities.ItemHandler.ENTITY} lookups done by the menus and the drone logic.
 */
public interface ModuleInventoryHolder {
	EntityModuleContainer getCombinedInventory();
}
