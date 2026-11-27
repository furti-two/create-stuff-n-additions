package net.furtitwo.createstuffadditions.mixins.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.client.equipment.SteamBarDecorator;

/**
 * PORT: NeoForge RegisterItemDecorationsEvent / IItemDecorator have no Fabric API equivalent. NeoForge runs its
 * ItemDecoratorHandler at the end of renderItemDecorations (after the vanilla bar and count), so this injects at TAIL.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsItemDecorationsMixin {
	@Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
	private void create_sa$renderSteamBars(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
		SteamBarDecorator.decorate((GuiGraphics) (Object) this, font, stack, x, y);
	}
}
