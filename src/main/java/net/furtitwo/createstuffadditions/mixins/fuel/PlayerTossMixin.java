package net.furtitwo.createstuffadditions.mixins.fuel;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.logic.tank.TossRefuelling;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * PORT: NeoForge {@code ItemTossEvent} (no Fabric API equivalent). NeoForge fires it from {@code Player.drop(ItemStack, boolean)}
 * (inventory screens, creative tab, items given back that do not fit); the Q key path is in {@link ServerPlayerTossMixin}.
 * The 3-argument {@code drop} (death drops, Inventory.dropAll) is deliberately not hooked, like NeoForge.
 */
@Mixin(Player.class)
public abstract class PlayerTossMixin {
	@Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"), cancellable = true)
	private void create_sa$onToss(ItemStack stack, boolean dropAround, CallbackInfoReturnable<ItemEntity> cir) {
		if (TossRefuelling.onItemToss((Player) (Object) this, stack))
			cir.setReturnValue(null);
	}
}
