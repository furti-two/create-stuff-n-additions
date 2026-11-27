package net.furtitwo.createstuffadditions.logic.armor;

import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.item.NetheriteJetpackItem;
import net.furtitwo.createstuffadditions.util.PersistentData;

/**
 * PORT: Fabric registration of the armour unit's event handlers (NeoForge used @EventBusSubscriber).
 * Call {@link #init()} from {@code onInitialize} (common side).
 */
public final class ArmorEvents {
	private ArmorEvents() {
	}

	public static void init() {
		PersistentData.init();
		NetheriteFireImmunity.init();
		SlimeArmor.init();
		// PORT: IItemExtension.canElytraFly / elytraFlightTick -> EntityElytraEvents.CUSTOM (both sides)
		EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
			ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
			if (!(chest.getItem() instanceof NetheriteJetpackItem jetpack) || !jetpack.canElytraFly(chest, entity))
				return false;
			if (tickElytra)
				jetpack.elytraFlightTick(chest, entity, entity.getFallFlyingTicks());
			return true;
		});
	}
}
