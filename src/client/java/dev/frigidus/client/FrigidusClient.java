package dev.frigidus.client;

import dev.frigidus.Frigidus;
import dev.frigidus.client.command.ClientDebugCommand;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.network.ClientTemperatureSync;
import dev.frigidus.client.temperature.ClientTemperatureData;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class FrigidusClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		Frigidus.LOGGER.info("Initializing Frigidus client");

		ClientConfigManager.initialize();
		ClientTemperatureSync.register();
		ClientDebugCommand.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) {
				ClientTemperatureData.reset();
				return;
			}

			if (!client.isPaused()) {
				ClientTemperatureData.tick();
			}
		});

		Frigidus.LOGGER.info("Frigidus client initialized successfully");
	}
}