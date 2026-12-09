package net.furtitwo.createstuffadditions.mixins.client;

import net.furtitwo.createstuffadditions.client.GrapplinArmPose;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Points the arm holding a hooked Grapplin Whisk at its anchor once
 * the vanilla pose is set up (the player sleeves copy the arms after this).
 */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelGrapplinMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void create_sa$aimGrapplin(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		GrapplinArmPose.applyBothArms((HumanoidModel<?>) (Object) this, entity);
	}
}
