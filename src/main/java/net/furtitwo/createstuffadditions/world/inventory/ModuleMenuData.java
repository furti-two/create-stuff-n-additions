package net.furtitwo.createstuffadditions.world.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Opening data of the module menus, sent by the Fabric {@code ExtendedScreenHandlerType} (replaces the NeoForge
 * {@code openMenu(provider, buf -> ...)} extra data: player BlockPos, hand byte, entity id).
 *
 * @param pos      position written by the opener (the player block position for the modules)
 * @param hand     0 main hand / 1 off hand when the menu is bound to a held item, -1 otherwise
 * @param entityId id of the bound entity, -1 when not bound to an entity
 */
public record ModuleMenuData(BlockPos pos, int hand, int entityId) {
	public static final StreamCodec<RegistryFriendlyByteBuf, ModuleMenuData> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, ModuleMenuData::pos,
			ByteBufCodecs.VAR_INT, ModuleMenuData::hand,
			ByteBufCodecs.VAR_INT, ModuleMenuData::entityId,
			ModuleMenuData::new);

	/** Menu bound to an entity (what the module entities open). */
	public static ModuleMenuData forEntity(BlockPos pos, int entityId) {
		return new ModuleMenuData(pos, -1, entityId);
	}

	public boolean boundToEntity() {
		return entityId >= 0;
	}

	public boolean boundToItem() {
		return hand >= 0 && entityId < 0;
	}
}
