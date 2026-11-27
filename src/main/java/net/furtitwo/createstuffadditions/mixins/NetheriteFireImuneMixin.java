package net.furtitwo.createstuffadditions.mixins;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import net.furtitwo.createstuffadditions.logic.armor.NetheriteFireImmunity;
import net.furtitwo.createstuffadditions.util.PersistentData;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(value = Entity.class, priority = 1501)
public class NetheriteFireImuneMixin {
	@ModifyReturnValue(method = "fireImmune()Z", at = @At("RETURN"))
	public boolean create$onFireImmune(boolean original) {
		if (original)
			return true;
		// PORT: getPersistentData() -> Fabric attachment (peek: no tag is created for every entity asking)
		CompoundTag data = ((Entity) (Object) this).getAttached(PersistentData.TYPE);
		return data != null && data.getBoolean(NetheriteFireImmunity.FIRE_IMMUNE_KEY);
	}
}
