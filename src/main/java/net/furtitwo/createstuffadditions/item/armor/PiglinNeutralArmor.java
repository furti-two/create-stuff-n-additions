package net.furtitwo.createstuffadditions.item.armor;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * PORT: replaces NeoForge's {@code IItemExtension.makesPiglinsNeutral}, never called on Fabric.
 * Read by {@code mixins.armor.PiglinAiMixin} (injected into {@code PiglinAi.isWearingGold}).
 */
public interface PiglinNeutralArmor {
	boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer);
}
