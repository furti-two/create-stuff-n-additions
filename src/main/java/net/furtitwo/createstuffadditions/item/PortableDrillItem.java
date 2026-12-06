
package net.furtitwo.createstuffadditions.item;

import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import io.github.fabricators_of_create.porting_lib.item.EntitySwingListenerItem;
import io.github.fabricators_of_create.porting_lib.tool.ToolAction;
import io.github.fabricators_of_create.porting_lib.tool.ToolActions;
import io.github.fabricators_of_create.porting_lib.tool.addons.ToolActionItem;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.Screen;

import net.furtitwo.createstuffadditions.logic.tool.PortableDrill;
import net.furtitwo.createstuffadditions.util.TooltipLines;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;

import java.util.List;

// PORT: the empty Forge @Mod.EventBusSubscriber (no handlers) was dropped.
public class PortableDrillItem extends TieredItem implements ToolActionItem, FuelableItem, EntitySwingListenerItem {
	private static final Tier TOOL_TIER = new Tier() {
		@Override
		public int getUses() {
			return 0;
		}

		@Override
		public float getSpeed() {
			return 20f;
		}

		@Override
		public float getAttackDamageBonus() {
			return 0;
		}

		@Override
		public int getLevel() {
			return 2;
		}

		@Override
		public int getEnchantmentValue() {
			return 0;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.of(new ItemStack(Blocks.ANDESITE), new ItemStack(Items.IRON_INGOT));
		}
	};


	/** Enchanting table value: without it the table offers nothing, so the item's own enchantment could only come from books. */
	@Override
	public int getEnchantmentValue() {
		return 10;
	}

	public PortableDrillItem() {
		super(TOOL_TIER, new Item.Properties());
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
		if (slot != EquipmentSlot.MAINHAND)
			return super.getDefaultAttributeModifiers(slot);
		return ImmutableMultimap.of(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Tool modifier", 4, AttributeModifier.Operation.ADDITION),
				Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Tool modifier", -2.8, AttributeModifier.Operation.ADDITION));
	}

	/** PORT: Forge IForgeItem#isCorrectToolForDrops(ItemStack, BlockState) -> Fabric API FabricItem#isSuitableFor (same contract). */
	@Override
	public boolean isSuitableFor(ItemStack itemstack, BlockState blockstate) {
		return !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack localTool, ItemStack potentialFuel, Slot slot, ClickAction action, Player player, SlotAccess access) {
		return refuelFromCursor(localTool, potentialFuel, slot, action, player, access);
	}

	@Override
	public FuelType getFuelType() {
		return FuelType.STEAM;
	}


	/** Stack-less vanilla variant, for callers that skip the Fabric hook. */
	@Override
	public boolean isCorrectToolForDrops(BlockState blockstate) {
		return !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
	}

	/**
	 * PORT: Forge ToolActions -> Porting-Lib tool_actions (ToolActionItem). Porting-Lib's mixins honour them for sword
	 * sweep, shield block, shears, etc.; axe strip / shovel flatten / hoe till still only run from the vanilla tool classes'
	 * useOn, exactly like on Forge (a TieredItem has no useOn), so the drill never did those.
	 */
	@Override
	public boolean canPerformAction(ItemStack stack, ToolAction toolAction) {
		return ToolActions.DEFAULT_AXE_ACTIONS.contains(toolAction) || ToolActions.DEFAULT_HOE_ACTIONS.contains(toolAction) || ToolActions.DEFAULT_SHOVEL_ACTIONS.contains(toolAction) || ToolActions.DEFAULT_PICKAXE_ACTIONS.contains(toolAction)
				|| ToolActions.DEFAULT_SWORD_ACTIONS.contains(toolAction);
	}

	@Override
	public float getDestroySpeed(ItemStack itemstack, BlockState blockstate) {
		return 20f;
	}

	@Override
	public boolean mineBlock(ItemStack itemstack, Level world, BlockState blockstate, BlockPos pos, LivingEntity entity) {
		itemstack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
		PortableDrill.onBlockBroken(world, pos, blockstate, entity, itemstack);
		return true;
	}

	@Override
	public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
		itemstack.hurtAndBreak(2, sourceentity, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
		return true;
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return true;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return false;
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 16777215;
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
		Level world = tooltipLevel;
		// PORT: Forge FLUID_HANDLER_ITEM capability -> FuelStorage (mB, tank 0 = lava, tank 1 = water)
		int fuel = Math.round(FuelStorage.amount(stack, 0) * 0.1f);
		int water = Math.round(FuelStorage.amount(stack, 1) * 0.1f);
		int max = world != null ? (int) Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
		if (Screen.hasShiftDown()) {
			list.add(Component.translatable("item_desc.holdshift"));
			list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " \u00A78" + fuel + "/" + max));
			list.add(Component.literal(Component.translatable("item_desc.water").getString() + " \u00A78" + water + "/" + max));
			list.add(Component.literal(" "));
			list.addAll(TooltipLines.wrap(Component.translatable("item_desc.portable_drill.desc").getString(), 0));
		} else {
			list.add(Component.translatable("item_desc.holdshift"));
			list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " \u00A78" + fuel + "/" + max));
			list.add(Component.literal(Component.translatable("item_desc.water").getString() + " \u00A78" + water + "/" + max));
		}
		super.appendHoverText(stack, tooltipLevel, list, flag);
	}

	/** PORT: Forge IForgeItem#onEntitySwing -> Porting-Lib EntitySwingListenerItem; true cancels the arm swing, as on Forge. */
	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		return true;
	}

	// PORT: Forge initializeClient(SimpleCustomRenderer BEWLR) removed: the client entrypoint registers PortableDrillItemRenderer
	// for this item (BuiltinItemRendererRegistry), see the unit's entrypoint hooks.

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		if (selected)
			PortableDrill.onSelectedTick(entity, itemstack);
	}
}
