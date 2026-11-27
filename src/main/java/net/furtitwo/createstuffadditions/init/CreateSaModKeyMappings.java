
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;

import net.furtitwo.createstuffadditions.network.IncreaseReachMessage;
import net.furtitwo.createstuffadditions.network.FlyingMessage;
import net.furtitwo.createstuffadditions.network.DecreaseReachMessage;

@Environment(EnvType.CLIENT)
public class CreateSaModKeyMappings {
	public static final KeyMapping FLYING = new KeyMapping("key.create_sa.flying", GLFW.GLFW_KEY_SPACE, "key.categories.movement") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				ClientPlayNetworking.send(new FlyingMessage(0, 0));
				FlyingMessage.pressAction(Minecraft.getInstance().player, 0, 0);
				FLYING_LASTPRESS = System.currentTimeMillis();
			} else if (isDownOld != isDown && !isDown) {
				int dt = (int) (System.currentTimeMillis() - FLYING_LASTPRESS);
				ClientPlayNetworking.send(new FlyingMessage(1, dt));
				FlyingMessage.pressAction(Minecraft.getInstance().player, 1, dt);
			}
			isDownOld = isDown;
		}
	};
	public static final KeyMapping INCREASE_REACH = new KeyMapping("key.create_sa.increase_reach", GLFW.GLFW_KEY_UP, "key.categories.gameplay") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				ClientPlayNetworking.send(new IncreaseReachMessage(0, 0));
				IncreaseReachMessage.pressAction(Minecraft.getInstance().player, 0, 0);
			}
			isDownOld = isDown;
		}
	};
	public static final KeyMapping DECREASE_REACH = new KeyMapping("key.create_sa.decrease_reach", GLFW.GLFW_KEY_DOWN, "key.categories.gameplay") {
		private boolean isDownOld = false;

		@Override
		public void setDown(boolean isDown) {
			super.setDown(isDown);
			if (isDownOld != isDown && isDown) {
				ClientPlayNetworking.send(new DecreaseReachMessage(0, 0));
				DecreaseReachMessage.pressAction(Minecraft.getInstance().player, 0, 0);
			}
			isDownOld = isDown;
		}
	};
	private static long FLYING_LASTPRESS = 0;

	/**
	 * PORT: RegisterKeyMappingsEvent -> KeyBindingHelper, ClientTickEvent.Post -> ClientTickEvents.END_CLIENT_TICK.
	 * Call once from the ClientModInitializer. The C2S payloads (FlyingMessage, IncreaseReachMessage,
	 * DecreaseReachMessage) must be registered with PayloadTypeRegistry.playC2S() in common code.
	 */
	public static void registerKeyMappings() {
		KeyBindingHelper.registerKeyBinding(FLYING);
		KeyBindingHelper.registerKeyBinding(INCREASE_REACH);
		KeyBindingHelper.registerKeyBinding(DECREASE_REACH);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.screen == null) {
				FLYING.consumeClick();
				INCREASE_REACH.consumeClick();
				DECREASE_REACH.consumeClick();
			}
		});
	}
}
