package net.furtitwo.createstuffadditions.mixins.tools;

import net.furtitwo.createstuffadditions.item.PortableDrillItem;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/**
 * PORT: NeoForge replaces the {@code instanceof SwordItem} sweep check of {@code Player.attack} with
 * {@code canPerformAction(ItemAbilities.SWORD_SWEEP)}. The Portable Drill declared the sword abilities, so it could
 * sweep. Fabric has no ItemAbility: this mixin widens the (single) instanceof check to the drill.
 */
@Mixin(Player.class)
public abstract class PlayerSweepMixin {
	@ModifyExpressionValue(method = "attack", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/item/SwordItem"))
	private boolean create_sa$drillSweeps(boolean isSword) {
		return isSword || ((Player) (Object) this).getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof PortableDrillItem;
	}
}
