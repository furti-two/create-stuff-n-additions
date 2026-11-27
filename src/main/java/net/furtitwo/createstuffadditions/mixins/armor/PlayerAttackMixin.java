package net.furtitwo.createstuffadditions.mixins.armor;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.furtitwo.createstuffadditions.logic.armor.ExoskeletonPunch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * PORT: NeoForge's {@code CriticalHitEvent} (fired by {@code Player.attack} for every valid melee hit, critical or not,
 * on both sides, right before the target is hurt). Fabric API has no equivalent, so we hook the same spot: just before
 * the main {@code target.hurt(source, damage)} call.
 */
@Mixin(Player.class)
public abstract class PlayerAttackMixin {
	@Inject(method = "attack(Lnet/minecraft/world/entity/Entity;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", ordinal = 0))
	private void create_sa$exoskeletonPunch(Entity target, CallbackInfo ci) {
		ExoskeletonPunch.onAttack((Player) (Object) this, target);
	}
}
