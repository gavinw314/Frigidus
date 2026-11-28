package dev.frigidus.client.hud;

import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.temperature.ClientTemperatureData;
import net.minecraft.client.MinecraftClient;

public final class HudVisibility {

    private HudVisibility() {
    }

    public static boolean canRender(MinecraftClient client) {
        if (client == null
                || client.player == null
                || client.world == null) {
            return false;
        }

        if (!ClientConfigManager.hud().enabled) {
            return false;
        }

        if (client.options.hudHidden) {
            return false;
        }

        if (!client.player.isAlive()) {
            return false;
        }

        return ClientTemperatureData.isSynchronized()
                && ClientTemperatureData.isActive();
    }

    public static boolean shouldShow(MinecraftClient client) {
        if (!canRender(client)) {
            return false;
        }

        ClientConfig.HudConfig config = ClientConfigManager.hud();

        if (!config.autoHide) {
            return true;
        }

        if (ClientTemperatureData.getWarmth()
                < config.hideAboveWarmth) {
            return true;
        }

        return config.showWhenCooling
                && ClientTemperatureData.isCooling();
    }
}