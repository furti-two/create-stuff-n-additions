
package net.furtitwo.createstuffadditions.client.renderer.entity;

import net.minecraft.resources.ResourceLocation;

import net.furtitwo.createstuffadditions.util.EntityPersistentData;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.furtitwo.createstuffadditions.entity.FanModuleEntity;
import net.furtitwo.createstuffadditions.client.model.Modelfan_module;

public class FanModuleRenderer extends MobRenderer<FanModuleEntity, Modelfan_module<FanModuleEntity>> {
	public FanModuleRenderer(EntityRendererProvider.Context context) {
		super(context, new Modelfan_module<FanModuleEntity>(context.bakeLayer(Modelfan_module.LAYER_LOCATION)), 0.1f);
	}

	@Override
	// PORT-TODO: getPersistentData() -> EntityPersistentData (shared Fabric attachment, not synced, same as NeoForge). The texture only changes if the logic (logic/drone/*) writes these tags with EntityPersistentData on the logical client too; otherwise sync via SynchedEntityData or attachment syncWith.
	public ResourceLocation getTextureLocation(FanModuleEntity entity) {
		if (EntityPersistentData.get(entity).getBoolean("tagActive")) {
			return ResourceLocation.parse("create_sa:textures/entities/fan_module_on.png");
		}
		return ResourceLocation.parse("create_sa:textures/entities/fan_module_off.png");
	}
}
