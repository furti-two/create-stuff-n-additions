package net.furtitwo.createstuffadditions.logic.armor;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.furtitwo.createstuffadditions.item.armor.ExoskeletonItem;

/**
 * Bare-handed hits from a player wearing a fuelled exoskeleton push the target along the player's look direction.
 * PORT: NeoForge CriticalHitEvent -> {@code mixins.armor.PlayerAttackMixin} (Player.attack, before the target is hurt, both sides).
 */
public final class ExoskeletonPunch {
	private ExoskeletonPunch() {
	}

	public static void onAttack(Player attacker, Entity target) {
		if (!attacker.getMainHandItem().isEmpty() || ExoskeletonItem.getPoweredWornBy(attacker).isEmpty())
			return;
		if (!attacker.level().isClientSide())
			attacker.level().playSound(null, attacker.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.25f, 3f);
		Vec3 push = attacker.getLookAngle().scale(0.5);
		target.setDeltaMovement(target.getDeltaMovement().add(push));
	}
}
