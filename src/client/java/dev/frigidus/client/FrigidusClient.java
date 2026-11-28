package dev.frigidus.client;

import dev.frigidus.Frigidus;
import net.fabricmc.api.ClientModInitializer;

public final class FrigidusClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		Frigidus.LOGGER.info("Initializing Frigidus client");

		Frigidus.LOGGER.info("Frigidus client initialized successfully");
	}
}