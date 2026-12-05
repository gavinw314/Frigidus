package dev.frigidus;

import dev.frigidus.attribute.FrigidusAttributes;
import dev.frigidus.command.FrigidusCommands;
import dev.frigidus.command.ServerConfigCommands;
import dev.frigidus.command.ServerUtilityCommands;
import dev.frigidus.command.TemperatureDebugCommand;
import dev.frigidus.compat.CompatibilityManager;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.event.PlayerTemperatureEvents;
import dev.frigidus.network.ServerInsulationSync;
import dev.frigidus.network.ServerTemperatureSync;
import dev.frigidus.temperature.engine.TemperatureTicker;
import dev.frigidus.temperature.punishment.PunishmentTicker;import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Frigidus implements ModInitializer {

	public static final String MOD_ID = "frigidus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Frigidus");

		FrigidusAttributes.initialize();

		ConfigManager.initialize();
		CompatibilityManager.initialize();

		PlayerTemperatureEvents.register();

		FrigidusCommands.register();
		TemperatureDebugCommand.register();
		ServerConfigCommands.register();
		ServerUtilityCommands.register();

		TemperatureTicker.register();
		PunishmentTicker.register();
		dev.frigidus.network.ServerClientHandshake.register();
		ServerTemperatureSync.register();
		ServerInsulationSync.register();
		dev.frigidus.network.ServerFoodWarmthSync.register();

		LOGGER.info("Frigidus initialized successfully");
	}}