package dev.frigidus.client;

import dev.frigidus.Frigidus;
import dev.frigidus.client.command.ClientConfigCommands;
import dev.frigidus.client.command.ClientDebugCommand;
import dev.frigidus.client.command.ClientUtilityCommands;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.hud.HudAnimation;
import dev.frigidus.client.hud.HudVisibility;
import dev.frigidus.client.hud.TemperatureHud;
import dev.frigidus.client.network.ClientInsulationSync;
import dev.frigidus.client.network.ClientTemperatureSync;
import dev.frigidus.client.temperature.ClientTemperatureData;
import dev.frigidus.client.tooltip.InsulationTooltip;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class FrigidusClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		Frigidus.LOGGER.info("Initializing Frigidus client");

		ClientConfigManager.initialize();

		dev.frigidus.client.network.ClientHandshake.register();
		ClientTemperatureSync.register();
		ClientInsulationSync.register();
		InsulationTooltip.register();
		dev.frigidus.client.network.ClientFoodWarmthSync.register();
		dev.frigidus.client.tooltip.FoodWarmthTooltip.register();

		ClientDebugCommand.register();
		ClientConfigCommands.register();		ClientUtilityCommands.register();

		HudRenderCallback.EVENT.register(new TemperatureHud());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) {
				ClientTemperatureData.reset();
				HudVisibility.reset();
				HudAnimation.reset();
				return;
			}

			if (!client.isPaused()) {
				ClientTemperatureData.tick();
				HudVisibility.tick(client);
				HudAnimation.tick(client);
			}
		});

		ClientPlayConnectionEvents.INIT.register(
				(handler, client) -> {
					HudVisibility.reset();
					HudAnimation.reset();
				}
		);

		ClientPlayConnectionEvents.DISCONNECT.register(
				(handler, client) -> {
					HudVisibility.reset();
					HudAnimation.reset();
				}
		);

		Frigidus.LOGGER.info("Frigidus client initialized successfully");
	}
}