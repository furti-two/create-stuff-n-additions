package net.furtitwo.createstuffadditions.item;

import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;

import net.furtitwo.createstuffadditions.util.TooltipLines;
import net.furtitwo.createstuffadditions.util.TooltipContextLevel;
import net.furtitwo.createstuffadditions.logic.gadget.BlockPicker;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;

import org.jetbrains.annotations.Nullable;

import java.util.List;

import com.simibubi.create.foundation.item.CustomArmPoseItem;

/**
 * PORT: the custom item renderer ({@code initializeClient} + {@code SimpleCustomRenderer}) is registered client side with
 * {@code BuiltinItemRendererRegistry} (see the client entrypoint), NeoForge's {@code IClientItemExtensions} does not exist.
 */
public class BlockPickerItem extends Item implements CustomArmPoseItem, FuelableItem, SwingAwareItem {
	@Override
	public FuelType getFuelType() {
		return FuelType.HYDRAULIC;
	}


	/** Enchanting table value: without it the table offers nothing, so the item's own enchantment could only come from books. */
	@Override
	public int getEnchantmentValue() {
		return 10;
	}

	public BlockPickerItem() {
		super(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON));
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Environment(EnvType.CLIENT)
	@Override
	public int getBarWidth(ItemStack stack) {
		Entity entity = Minecraft.getInstance().player != null ? Minecraft.getInstance().player : null;
		// FuelStorage.amount is 0 when the stack has no fluid storage (old "handler == null -> 0" case).
		int amount = Math.round(FuelStorage.amount(stack, 0) * 0.1f);
		float capacity = 1600f;
		if (entity != null)
			capacity = (float) Math.round(CreateSaModVariables.MapVariables.get(entity.level()).gadgetCapacity);
		int width = (int) ((amount / capacity) * 13f);
		return Math.min(width, 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 8361684;
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
		// PORT: TooltipContext.level() is a NeoForge addition.
		Level world = TooltipContextLevel.of(context);
		int water = Math.round(FuelStorage.amount(stack, 0) * 0.1f);
		int max = world != null ? (int) Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
		if (Screen.hasShiftDown()) {
			list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f")));
			list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
			list.add(Component.literal(" "));
			list.addAll(TooltipLines.wrap(Component.translatable("item_desc.block_picker.desc").getString(), 0));
			list.add(Component.literal(" "));
			list.add(Component.literal(Component.translatable("item_desc.used").getString()));
			list.addAll(TooltipLines.wrap(Component.translatable("item_desc.block_picker.desc2").getString(), 1));
		} else {
			list.add(Component.translatable("item_desc.holdshift"));
			list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
		}
		super.appendHoverText(stack, context, list, flag);
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return true;
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack localTool, ItemStack potentialFuel, Slot slot, ClickAction action, Player player, SlotAccess access) {
		return refuelFromCursor(localTool, potentialFuel, slot, action, player, access);
	}

	protected void playSound(Player player, SoundEvent soundEvent) {
		player.playSound(soundEvent, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.1f);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		BlockPicker.onUse(world, entity.getX(), entity.getY(), entity.getZ(), ar.getObject());
		return ar;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		super.useOn(context);
		BlockPicker.onUseOnBlock(context.getLevel(), context.getClickedPos(), context.getItemInHand());
		return InteractionResult.PASS;
	}

	/** PORT: called by {@code LivingEntitySwingMixin} (NeoForge {@code IItemExtension.onEntitySwing}); false keeps the swing. */
	@Override
	public boolean onEntitySwing(ItemStack itemstack, LivingEntity entity) {
		BlockPicker.onSwing(entity, itemstack);
		return false;
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		if (!world.isClientSide())
			FuelStorage.migrateLegacy(itemstack, getFuelType());
		super.inventoryTick(itemstack, world, entity, slot, selected);
		if (selected)
			BlockPicker.onHeldTick(world, entity, itemstack);
	}

	/**
	 * PORT: NeoForge {@code shouldCauseReequipAnimation} -> {@code FabricItem.allowComponentsUpdateAnimation}. Fabric only
	 * asks when the item stays the same and its components change (the case that matters here: the custom data changes every tick).
	 */
	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	@Override
	@Nullable
	public ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand) {
		if (player.getUsedItemHand() == hand && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("tagAction")) {
			return ArmPose.BOW_AND_ARROW;
		}
		return ArmPose.ITEM;
	}
}
