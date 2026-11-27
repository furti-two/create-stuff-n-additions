package net.furtitwo.createstuffadditions.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.Minecraft;

import net.furtitwo.createstuffadditions.init.CreateSaModMenus.GuiSyncMessage;
import net.furtitwo.createstuffadditions.client.gui.VaultModuleGUIScreen;
import net.furtitwo.createstuffadditions.client.gui.BrassDroneGUIScreen;

import java.util.HashMap;

@Environment(EnvType.CLIENT)
public class CreateSaModScreens {
	/** PORT: RegisterMenuScreensEvent -> MenuScreens.register (made accessible by Fabric API's transitive access widener). */
	public static void clientLoad() {
		MenuScreens.register(CreateSaModMenus.BRASS_DRONE_GUI.get(), BrassDroneGUIScreen::new);
		MenuScreens.register(CreateSaModMenus.VAULT_MODULE_GUI.get(), VaultModuleGUIScreen::new);
	}

	/** Called client side by CreateSaModMenus.GuiSyncMessage.handleData (receiver registered by CreateSaClientNetworking). */
	public static void handleTextBoxMessage(GuiSyncMessage message) {
		String editbox = message.editbox();
		String value = message.value();
		Screen currentScreen = Minecraft.getInstance().screen;
		if (currentScreen instanceof WidgetScreen sc) {
			HashMap<String, Object> widgets = sc.getWidgets();
			Object obj = widgets.get("text:" + editbox);
			if (obj instanceof EditBox box) {
				box.setValue(value);
			}
		}
	}

	public interface WidgetScreen {
		HashMap<String, Object> getWidgets();
	}
}
