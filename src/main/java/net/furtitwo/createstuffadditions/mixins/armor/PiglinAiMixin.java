package net.furtitwo.createstuffadditions.mixins.armor;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.item.armor.PiglinNeutralArmor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** PORT: NeoForge called {@code ItemStack.makesPiglinsNeutral} from {@code PiglinAi.isWearingGold}; Fabric has no hook. */
@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
	@Inject(method = "isWearingGold(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
	private static void create_sa$piglinNeutralArmor(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
		for (ItemStack stack : entity.getArmorAndBodyArmorSlots()) {
			if (stack.getItem() instanceof PiglinNeutralArmor armor && armor.makesPiglinsNeutral(stack, entity)) {
				cir.setReturnValue(true);
				return;
			}
		}
	}
}
