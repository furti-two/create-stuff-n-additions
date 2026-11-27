
package net.furtitwo.createstuffadditions.client.renderer.entity;

import net.minecraft.resources.ResourceLocation;

import net.furtitwo.createstuffadditions.util.EntityPersistentData;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.furtitwo.createstuffadditions.entity.BrassDroneEntity;
import net.furtitwo.createstuffadditions.client.model.Modelbrass_drone;

public class BrassDroneRenderer extends MobRenderer<BrassDroneEntity, Modelbrass_drone<BrassDroneEntity>> {
	public BrassDroneRenderer(EntityRendererProvider.Context context) {
		super(context, new Modelbrass_drone<BrassDroneEntity>(context.bakeLayer(Modelbrass_drone.LAYER_LOCATION)), 0.4f);
	}

	@Override
	// PORT-TODO: getPersistentData() -> EntityPersistentData (shared Fabric attachment, not synced, same as NeoForge). The texture only changes if the logic (logic/drone/*) writes these tags with EntityPersistentData on the logical client too; otherwise sync via SynchedEntityData or attachment syncWith.
	public ResourceLocation getTextureLocation(BrassDroneEntity entity) {
		if (!EntityPersistentData.get(entity).getBoolean("tagStatic")) {
            if (EntityPersistentData.get(entity).getDouble("tagRotate") == 1)
                return ResourceLocation.parse("create_sa:textures/entities/brass_drone/active_drone_2.png");
            return ResourceLocation.parse("create_sa:textures/entities/brass_drone/active_drone_1.png");
        }

		return ResourceLocation.parse("create_sa:textures/entities/brass_drone/static_drone.png");
	}
}
