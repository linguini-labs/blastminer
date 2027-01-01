package com.jonny.client;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class BlastMinerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as
		// rendering.

		KeyMapping openSettings = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.blastminer.settings",
						GLFW.GLFW_KEY_B,
						KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(
				client -> {
					while (openSettings.consumeClick()) {
						if (client.screen != null)
							continue;
						if (!client.isSingleplayer())
							continue;
						client.setScreen(new BlastMinerSettingsScreen());
					}
				});

	}
}