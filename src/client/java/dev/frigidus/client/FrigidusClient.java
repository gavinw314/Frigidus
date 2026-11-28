
package dev.frigidus.client;

import dev.frigidus.Frigidus;
import dev.frigidus.client.config.ClientConfigManager;
import net.fabricmc.api.ClientModInitializer;

public final class FrigidusClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		Frigidus.LOGGER.info("Initializing Frigidus client");

		ClientConfigManager.initialize();

		Frigidus.LOGGER.info(
				"Frigidus client initialized successfully"
		);
	}
}
