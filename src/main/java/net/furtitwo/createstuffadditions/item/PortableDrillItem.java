
package net.furtitwo.createstuffadditions.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.Screen;

import net.furtitwo.createstuffadditions.logic.tool.PortableDrill;
import net.furtitwo.createstuffadditions.util.TooltipLines;
import net.furtitwo.createstuffadditions.util.TooltipContextLevel;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;

import java.util.List;

/**
 * PORT: the custom item renderer ({@code initializeClient} + {@code SimpleCustomRenderer}) is registered client side with
 * {@code BuiltinItemRendererRegistry} (see the client entrypoint), NeoForge's {@code IClientItemExtensions} does not exist.
 * The swing cancel ({@code onEntitySwing}) goes through {@code LivingEntitySwingMixin}, the sword sweep (ItemAbility) through
 * {@code PlayerSweepMixin}.
 */
public class PortableDrillItem extends TieredItem implements SwingAwareItem {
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
		public TagKey<Block> getIncorrectBlocksForDrops() {
			return BlockTags.INCORRECT_FOR_IRON_TOOL;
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
		super(TOOL_TIER, new Item.Properties().attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
	}

	/**
	 * PORT: NeoForge {@code ModifyDefaultComponentsEvent} -> Fabric {@code DefaultItemComponentEvents.MODIFY}.
	 * The tier has 0 uses, so the drill is unbreakable: drop the MAX_DAMAGE component TieredItem adds
	 * (vanilla {@code DataComponentMap.Builder.set(type, null)} removes it; {@code remove} is NeoForge only).
	 * Must be called from {@code onInitialize} (the event fires when the item registry freezes).
	 */
	public static void registerDefaultComponents() {
		DefaultItemComponentEvents.MODIFY.register(context -> context.modify(item -> item instanceof PortableDrillItem, (builder, item) -> builder.set(DataComponents.MAX_DAMAGE, null)));
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack itemstack, BlockState blockstate) {
		return !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
	}

	// PORT: NeoForge canPerformAction(DEFAULT_AXE/HOE/SHOVEL/PICKAXE/SWORD_ACTIONS) has no Fabric equivalent (no ItemAbility).
	// Digging is already covered by getDestroySpeed/isCorrectToolForDrops below, the sword sweep by PlayerSweepMixin.
	// PORT-TODO: other mods that asked NeoForge "can this item strip/till/flatten/dig?" (ItemAbility queries) no longer see
	// the drill as an axe/hoe/shovel/pickaxe; the drill itself never stripped/tilled on use (no useOn), so vanilla behaviour is unchanged.

	@Override
	public float getDestroySpeed(ItemStack itemstack, BlockState blockstate) {
		return 20f;
	}

	@Override
	public boolean mineBlock(ItemStack itemstack, Level world, BlockState blockstate, BlockPos pos, LivingEntity entity) {
		itemstack.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
		PortableDrill.onBlockBroken(world, pos, blockstate, entity, itemstack);
		return true;
	}

	@Override
	public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
		itemstack.hurtAndBreak(2, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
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
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
		// PORT: TooltipContext.level() is a NeoForge addition.
		Level world = TooltipContextLevel.of(context);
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
		super.appendHoverText(stack, context, list, flag);
	}

	/** PORT: called by {@code LivingEntitySwingMixin} (NeoForge {@code IItemExtension.onEntitySwing}); true cancels the swing. */
	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		return true;
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		if (selected)
			PortableDrill.onSelectedTick(entity, itemstack);
	}
}
