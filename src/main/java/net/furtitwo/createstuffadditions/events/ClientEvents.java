package net.furtitwo.createstuffadditions.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;

import net.furtitwo.createstuffadditions.client.equipment.ArmorModelCache;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisual;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisuals;
import net.furtitwo.createstuffadditions.client.equipment.FuelableChestplateArmorRenderer;
import net.furtitwo.createstuffadditions.client.equipment.FuelableChestplateLayer;
import net.furtitwo.createstuffadditions.client.renderer.item.BlockPickerItemRenderer;
import net.furtitwo.createstuffadditions.client.renderer.item.GrapplinWhiskItemRenderer;
import net.furtitwo.createstuffadditions.client.renderer.item.PortableDrillItemRenderer;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;

import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;

import com.mojang.blaze3d.vertex.PoseStack;

import org.jetbrains.annotations.Nullable;

/**
 * Client events of the powered equipment and item renderers.
 * PORT: the NeoForge {@code @EventBusSubscriber} classes (game bus + mod bus) become Fabric callbacks registered from
 * {@link #register()}, called by {@code CreateSaClient.init()} in the client entrypoint (items are already registered then).
 */
@Environment(EnvType.CLIENT)
public final class ClientEvents {
	/** Chestplate worn by the local player when it replaces the first-person arm, refreshed every client tick. */
	@Nullable
	private static Item firstPersonItem;

	private ClientEvents() {
	}

	public static void register() {
		// PORT: ClientTickEvent.Post -> ClientTickEvents.END_CLIENT_TICK
		ClientTickEvents.END_CLIENT_TICK.register(mc -> onTickPost());
		// PORT: EntityRenderersEvent.AddLayers -> LivingEntityFeatureRendererRegistrationCallback (fired per renderer on every renderer reload)
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			ArmorModelCache.clear();
			FuelableChestplateLayer.registerOn(renderer, helper);
		});
		registerArmorRenderers();
		registerItemRenderers();
		// PORT: RenderArmEvent -> mixins.client.PlayerRendererArmMixin calls renderFirstPersonArm
		// PORT: RegisterItemDecorationsEvent -> mixins.client.GuiGraphicsItemDecorationsMixin calls SteamBarDecorator.decorate
	}

	private static void onTickPost() {
		Minecraft mc = Minecraft.getInstance();
		firstPersonItem = null;
		if (mc.level == null || mc.player == null)
			return;
		Item chest = mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem();
		ChestplateVisual visual = ChestplateVisuals.get(chest);
		if (visual != null && visual.firstPerson() != null)
			firstPersonItem = chest;
	}

	/**
	 * Replaces the local player's first-person arm with the worn chestplate's arm.
	 * PORT: was a RenderArmEvent listener (EventPriority.LOWEST, cancels the vanilla arm); called from the HEAD of
	 * PlayerRenderer.renderRightHand/renderLeftHand, which is where NeoForge fired the event. There is no listener ordering any more.
	 *
	 * @return true when the vanilla arm must not be rendered
	 */
	public static boolean renderFirstPersonArm(PoseStack poseStack, MultiBufferSource buffers, int packedLight, HumanoidArm side) {
		Item item = firstPersonItem;
		if (item == null)
			return false;
		ChestplateVisual visual = ChestplateVisuals.get(item);
		if (visual == null || visual.firstPerson() == null)
			return false;
		ChestplateVisual.FirstPerson spec = visual.firstPerson();
		ChestplateVisual.Parts parts = ArmorModelCache.firstPerson(item, spec);
		ModelPart arm = side == HumanoidArm.LEFT ? parts.leftArm() : parts.rightArm();
		arm.xRot = 0;
		arm.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(spec.texture())), packedLight, OverlayTexture.NO_OVERLAY);
		return true;
	}

	/** PORT: RegisterClientExtensionsEvent + IClientItemExtensions#getHumanoidArmorModel -> Fabric ArmorRenderer. */
	private static void registerArmorRenderers() {
		ChestplateVisuals.all().forEach((item, visual) -> ArmorRenderer.register(new FuelableChestplateArmorRenderer(item, visual), item));
	}

	/**
	 * PORT: the items' NeoForge {@code initializeClient(IClientItemExtensions)} with Create's SimpleCustomRenderer ->
	 * BuiltinItemRendererRegistry, the way Create Fabric registers its own custom rendered items.
	 */
	private static void registerItemRenderers() {
		itemRenderer(CreateSaModItems.BLOCK_PICKER.get(), new BlockPickerItemRenderer());
		itemRenderer(CreateSaModItems.GRAPPLIN_WHISK.get(), new GrapplinWhiskItemRenderer());
		itemRenderer(CreateSaModItems.PORTABLE_DRILL.get(), new PortableDrillItemRenderer());
	}

	private static void itemRenderer(Item item, CustomRenderedItemModelRenderer renderer) {
		BuiltinItemRendererRegistry.INSTANCE.register(item, SimpleCustomRenderer.create(item, renderer));
	}
}
