
package net.furtitwo.createstuffadditions.item;

import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;

import net.furtitwo.createstuffadditions.util.TooltipLines;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;

import org.jetbrains.annotations.Nullable;

import java.util.List;

import com.simibubi.create.foundation.item.CustomArmPoseItem;

import io.github.fabricators_of_create.porting_lib.item.ReequipAnimationItem;

public class GrapplinWhiskItem extends Item implements CustomArmPoseItem, FuelableItem, ReequipAnimationItem {
	@Override
	public FuelType getFuelType() {
		return FuelType.HEAT;
	}


	/** Enchanting table value: without it the table offers nothing, so the item's own enchantment could only come from books. */
	@Override
	public int getEnchantmentValue() {
		return 10;
	}

	public GrapplinWhiskItem() {
		super(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON));
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return true;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Environment(EnvType.CLIENT)
	@Override
	public int getBarWidth(ItemStack stack) {
		Entity entity = Minecraft.getInstance().player != null ? Minecraft.getInstance().player : null;
		// PORT: Forge FLUID_HANDLER_ITEM capability -> FuelStorage (the mod's single fluid access point, mB)
		int amount = Math.round(FuelStorage.amount(stack, 0) * 0.1f);
		float capacity = 1600f;
		if (entity != null)
			capacity = (float) Math.round(CreateSaModVariables.MapVariables.get(entity.level()).gadgetCapacity);
		int width = (int) ((amount / capacity) * 13f);
		return Math.min(width, 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 16099696;
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
		Level world = tooltipLevel;
		int fuel = Math.round(FuelStorage.amount(stack, 0) * 0.1f);
		int max = world != null ? (int) Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
		if (Screen.hasShiftDown()) {
			list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("\u00A77", "\u00A7f")));
			list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " \u00A78" + fuel + "/" + max));
			list.add(Component.literal(" "));
			list.addAll(TooltipLines.wrap(Component.translatable("item_desc.grapplin_whisk.desc").getString(), 0));
			list.add(Component.literal(" "));
			list.add(Component.literal(Component.translatable("item_desc.used").getString()));
			list.addAll(TooltipLines.wrap(Component.translatable("item_desc.grapplin_whisk.desc2").getString(), 1));
		} else {
			list.add(Component.translatable("item_desc.holdshift"));
			list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " \u00A78" + fuel + "/" + max));
		}
		super.appendHoverText(stack, tooltipLevel, list, flag);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		ItemStack stack = entity.getItemInHand(hand);
		if (!GrapplinHook.toggle(world, entity, stack))
			return InteractionResultHolder.pass(stack);
		entity.swing(entity.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, true);
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack localTool, ItemStack potentialFuel, Slot slot, ClickAction action, Player player, SlotAccess access) {
		return refuelFromCursor(localTool, potentialFuel, slot, action, player, access);
	}

	protected void playSound(Player player, SoundEvent soundEvent) {
		player.playSound(soundEvent, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.1f);
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		if (!world.isClientSide())
			FuelStorage.migrateLegacy(itemstack, getFuelType());
		if (!(entity instanceof Player player))
			return;
		if (player.getMainHandItem() == itemstack || player.getOffhandItem() == itemstack)
			GrapplinHook.tickHeld(world, player, itemstack);
		else if (GrapplinHook.isHooked(itemstack))
			GrapplinHook.release(itemstack);
	}

	/** PORT: Forge IForgeItem override -> Porting-Lib ReequipAnimationItem (its ItemInHandRenderer mixin, same semantics). */
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return false;
	}

	@Override
	@Nullable
	public ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand) {
		// When hooked, HumanoidModelGrapplinMixin then points this arm at the anchor (GrapplinArmPose)
		return ArmPose.ITEM;
	}

	// PORT: Forge initializeClient(SimpleCustomRenderer BEWLR) removed: the client entrypoint registers GrapplinWhiskItemRenderer
	// for this item (BuiltinItemRendererRegistry), see the unit's entrypoint hooks.
}
