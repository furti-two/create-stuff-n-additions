package net.furtitwo.createstuffadditions;

import net.fabricmc.api.ModInitializer;

import net.furtitwo.createstuffadditions.init.CreateSaModBlocks;
import net.furtitwo.createstuffadditions.init.CreateSaModConfigs;
import net.furtitwo.createstuffadditions.init.CreateSaModEntities;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;
import net.furtitwo.createstuffadditions.init.CreateSaModMenus;
import net.furtitwo.createstuffadditions.init.CreateSaModParticleTypes;
import net.furtitwo.createstuffadditions.init.CreateSaModSounds;
import net.furtitwo.createstuffadditions.init.CreateSaModTabs;
import net.furtitwo.createstuffadditions.init.ModCapabilities;
import net.furtitwo.createstuffadditions.item.PortableDrillItem;
import net.furtitwo.createstuffadditions.item.armor.CSAArmorMaterials;
import net.furtitwo.createstuffadditions.logic.armor.ArmorEvents;
import net.furtitwo.createstuffadditions.logic.event.ConfigSync;
import net.furtitwo.createstuffadditions.logic.event.DevPlayerDrops;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;
import net.furtitwo.createstuffadditions.network.DecreaseReachMessage;
import net.furtitwo.createstuffadditions.network.FlyingMessage;
import net.furtitwo.createstuffadditions.network.IncreaseReachMessage;
import net.furtitwo.createstuffadditions.util.EntityPersistentData;
import net.furtitwo.createstuffadditions.util.PersistentData;

/**
 * Fabric common entry point (replaces the {@code @Mod} constructor of {@link CreateSaMod}).
 * Order matters: config first, registries (class loading) before creative tabs and capabilities,
 * payload types registered here (common side) before the client receivers of {@code CreateSaClientFabric}.
 */
public class CreateSaModFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		// Config (ModConfigSpec through Forge Config API Port)
		CreateSaModConfigs.register();

		// Shared services: server tick work queue + current server memo
		CreateSaMod.init();

		// Data attachments (create_sa:persistent_data), must exist before any world loads
		PersistentData.init();
		EntityPersistentData.init();

		// Registries (forces class loading)
		CreateSaModSounds.init();
		CSAArmorMaterials.init(); // before CreateSaModItems (Registry.registerForHolder on ARMOR_MATERIAL)
		CreateSaModBlocks.init();
		CreateSaModItems.init(); // after blocks (BRASS_CUBE block item)
		PortableDrillItem.registerDefaultComponents(); // DefaultItemComponentEvents.MODIFY, replaces ModifyDefaultComponentsEvent
		CreateSaModEntities.init(); // entity types + default attributes + ModuleItemStorage EntityApiLookup
		CreateSaModMenus.init(); // ExtendedScreenHandlerType menus + GuiSyncMessage S2C payload type
		CreateSaModTabs.init(); // after items
		CreateSaModParticleTypes.init();

		// Transfer API (needs config + items)
		ModCapabilities.init();

		// Networking (payload types + server receivers)
		CreateSaModVariables.init();
		FlyingMessage.register();
		IncreaseReachMessage.register();
		DecreaseReachMessage.register();

		// Events
		ArmorEvents.init();
		ConfigSync.register();
		DevPlayerDrops.register();
	}
}
