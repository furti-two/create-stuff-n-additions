package net.furtitwo.createstuffadditions.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * PORT: replaces NeoForge's {@code IItemExtension.onEntitySwing}, which Fabric never calls.
 * Called by {@code mixins.tools.LivingEntitySwingMixin} at the head of {@code LivingEntity.swing(InteractionHand, boolean)},
 * on both sides, for the stack in the swinging hand.
 */
public interface SwingAwareItem {
	/** @return true to cancel the swing (no arm animation, no swing packet), as with NeoForge. */
	boolean onEntitySwing(ItemStack stack, LivingEntity entity);
}
