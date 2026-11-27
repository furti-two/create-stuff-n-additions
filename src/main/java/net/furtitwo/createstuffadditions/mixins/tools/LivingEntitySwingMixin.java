package net.furtitwo.createstuffadditions.mixins.tools;

import net.furtitwo.createstuffadditions.item.SwingAwareItem;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * PORT: NeoForge patches the head of {@code LivingEntity.swing(InteractionHand, boolean)} to call
 * {@code IItemExtension.onEntitySwing} and returns early when it answers true. Fabric API has no equivalent,
 * so this mixin calls {@link SwingAwareItem#onEntitySwing} at the same place.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntitySwingMixin {
	@Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
	private void create_sa$onEntitySwing(InteractionHand hand, boolean updateSelf, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		ItemStack stack = self.getItemInHand(hand);
		if (!stack.isEmpty() && stack.getItem() instanceof SwingAwareItem item && item.onEntitySwing(stack, self))
			ci.cancel();
	}
}
