package net.furtitwo.createstuffadditions.client.equipment;

import com.mojang.blaze3d.systems.RenderSystem;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.fuel.FuelStorage;
import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.furtitwo.createstuffadditions.item.CustomFluidHandlerItemStack;

/**
 * Draws two ✨semi hardcoded✨ vanilla-style bar per fluid in inventory slots: fuel on top, water at the bottom
 * Works with plain {@code item/generated} models, unlike a custom item renderer.
 * <p>
 * PORT: NeoForge IItemDecorator + RegisterItemDecorationsEvent have no Fabric API equivalent. {@link #decorate} is called by
 * {@code mixins.client.GuiGraphicsItemDecorationsMixin} at the end of {@code GuiGraphics.renderItemDecorations}, where NeoForge's
 * ItemDecoratorHandler ran, for the items NeoForge registered it on: every {@link FuelableItem} with more than one tank.
 */
@Environment(EnvType.CLIENT)
public final class SteamBarDecorator {
	public static final SteamBarDecorator INSTANCE = new SteamBarDecorator();
	private static final int WIDTH = 13;

	private SteamBarDecorator() {
	}

	/** Same item set as the NeoForge RegisterItemDecorationsEvent loop. */
	public static boolean appliesTo(ItemStack stack) {
		return stack.getItem() instanceof FuelableItem fuelable && fuelable.getFuelType().tankCount() > 1;
	}

	/** Entry point of the mixin; mirrors NeoForge's ItemDecoratorHandler render-state reset. */
	public static void decorate(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
		if (stack.isEmpty() || !appliesTo(stack))
			return;
		resetRenderState();
		if (INSTANCE.render(graphics, font, stack, x, y))
			resetRenderState();
	}

	private static void resetRenderState() {
		RenderSystem.enableDepthTest();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
	}

	/** @return true when the render state must be reset (same contract as IItemDecorator#render) */
	public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
		if (!(stack.getItem() instanceof FuelableItem fuelable))
			return false;
		CustomFluidHandlerItemStack handler = FuelStorage.handler(stack);
		if (handler == null) return false;
		FuelType type = fuelable.getFuelType();
		int count = Math.min(type.tankCount(), handler.getTanks());
		for (int i = 0; i < count; i++) {
			int capacity = handler.getTankCapacity(i);
			float ratio = capacity <= 0 ? 0 : Math.min(1f, handler.getFluidInTank(i).getAmount() / (float) capacity);
			int barY = y + 13 - 2 * (count - 1 - i);
			int left = x + 2;
			// Draw the background and then the progress bar
			graphics.fill(RenderType.guiOverlay(), left, barY, left + WIDTH, barY + 2, 0xFF000000);
			graphics.fill(RenderType.guiOverlay(), left, barY, left + Math.round(WIDTH * ratio), barY + 1, 0xFF000000 | type.tank(i).barColor);
		}
		return false;
	}
}
