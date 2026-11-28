
package dev.frigidus;

import dev.frigidus.config.ConfigManager;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Frigidus implements ModInitializer {

	public static final String MOD_ID = "frigidus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Frigidus");

		ConfigManager.initialize();

		LOGGER.info("Frigidus initialized successfully");
	}
}
