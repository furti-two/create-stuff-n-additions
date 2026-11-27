
package net.furtitwo.createstuffadditions.client.renderer.entity;

import net.minecraft.resources.ResourceLocation;

import net.furtitwo.createstuffadditions.util.EntityPersistentData;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.furtitwo.createstuffadditions.entity.BrassCubeREntity;
import net.furtitwo.createstuffadditions.client.model.Modelbrass_cube;

public class BrassCubeRRenderer extends MobRenderer<BrassCubeREntity, Modelbrass_cube<BrassCubeREntity>> {
	public BrassCubeRRenderer(EntityRendererProvider.Context context) {
		super(context, new Modelbrass_cube<BrassCubeREntity>(context.bakeLayer(Modelbrass_cube.LAYER_LOCATION)), 0f);
	}

	@Override
	// PORT-TODO: getPersistentData() -> EntityPersistentData (shared Fabric attachment, not synced, same as NeoForge). The texture only changes if the logic (logic/drone/*) writes these tags with EntityPersistentData on the logical client too; otherwise sync via SynchedEntityData or attachment syncWith.
	public ResourceLocation getTextureLocation(BrassCubeREntity entity) {
		if (EntityPersistentData.get(entity).getBoolean("tagBall")) {
			return ResourceLocation.parse("create_sa:textures/entities/balloon.png");
		}
		return ResourceLocation.parse("create_sa:textures/entities/brass_cube.png");
	}
}
