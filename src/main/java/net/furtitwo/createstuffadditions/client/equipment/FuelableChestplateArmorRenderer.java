package net.furtitwo.createstuffadditions.client.equipment;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.component.DyedItemColor;

import net.furtitwo.createstuffadditions.item.armor.FuelableChestplateItem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * PORT: NeoForge {@code IClientItemExtensions#getHumanoidArmorModel} (swaps the model used by HumanoidArmorLayer) ->
 * Fabric {@link ArmorRenderer}, which replaces the whole armor piece. This reproduces what NeoForge's HumanoidArmorLayer does
 * with the swapped model: copy the parent pose, chest-slot visibility, one pass per material layer with the texture from
 * {@link FuelableChestplateItem#getArmorTexture} (NeoForge's ClientHooks.getArmorTexture), then armor trim and enchantment glint.
 */
@Environment(EnvType.CLIENT)
public final class FuelableChestplateArmorRenderer implements ArmorRenderer {
	/** Vanilla HumanoidArmorLayer default leather colour. */
	private static final int DEFAULT_DYE = -6265536;

	private final Item item;
	private final ChestplateVisual visual;

	public FuelableChestplateArmorRenderer(Item item, ChestplateVisual visual) {
		this.item = item;
		this.visual = visual;
	}

	@Override
	public void render(PoseStack ms, MultiBufferSource buffers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
		if (!(stack.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != slot)
			return;
		HumanoidModel<LivingEntity> model = ArmorModelCache.armor(item, visual);
		contextModel.copyPropertiesTo(model);
		// HumanoidArmorLayer#setPartVisibility for the chest slot (NeoForge copied it from the vanilla armor model)
		model.setAllVisible(false);
		model.body.visible = true;
		model.rightArm.visible = true;
		model.leftArm.visible = true;

		boolean inner = slot == EquipmentSlot.LEGS;
		ArmorMaterial material = armor.getMaterial().value();
		int dye = stack.is(ItemTags.DYEABLE) ? FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, DEFAULT_DYE)) : -1;
		for (ArmorMaterial.Layer layer : material.layers()) {
			int color = layer.dyeable() ? dye : -1;
			ResourceLocation texture = stack.getItem() instanceof FuelableChestplateItem chest ? chest.getArmorTexture(stack, entity, slot, layer, inner) : null;
			if (texture == null)
				texture = layer.texture(inner);
			model.renderToBuffer(ms, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, color);
		}

		ArmorTrim trim = stack.get(DataComponents.TRIM);
		if (trim != null) {
			TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET)
					.getSprite(inner ? trim.innerTexture(armor.getMaterial()) : trim.outerTexture(armor.getMaterial()));
			VertexConsumer trimConsumer = sprite.wrap(buffers.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
			model.renderToBuffer(ms, trimConsumer, light, OverlayTexture.NO_OVERLAY);
		}
		if (stack.hasFoil())
			model.renderToBuffer(ms, buffers.getBuffer(RenderType.armorEntityGlint()), light, OverlayTexture.NO_OVERLAY);
	}
}
