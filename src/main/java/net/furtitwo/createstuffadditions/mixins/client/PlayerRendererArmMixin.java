package net.furtitwo.createstuffadditions.mixins.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;

import net.furtitwo.createstuffadditions.events.ClientEvents;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * PORT: NeoForge RenderArmEvent has no Fabric API equivalent. NeoForge fires it right before ItemInHandRenderer calls
 * renderRightHand/renderLeftHand (first-person arm and map hands) and skips the call when cancelled; cancelling at the HEAD
 * of these two methods gives the same result.
 */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererArmMixin {
	@Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
	private void create_sa$renderRightHand(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, CallbackInfo ci) {
		if (ClientEvents.renderFirstPersonArm(poseStack, buffer, packedLight, HumanoidArm.RIGHT))
			ci.cancel();
	}

	@Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
	private void create_sa$renderLeftHand(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, CallbackInfo ci) {
		if (ClientEvents.renderFirstPersonArm(poseStack, buffer, packedLight, HumanoidArm.LEFT))
			ci.cancel();
	}
}
