package dev.frigidus.client.effects;

import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.temperature.ClientTemperatureData;
import net.minecraft.client.MinecraftClient;

public final class ScreenEffectVisibility {

    private ScreenEffectVisibility() {
    }

    public static boolean canRender(MinecraftClient client) {
        if (client == null
                || client.player == null
                || client.world == null) {
            return false;
        }

        if (!client.player.isAlive()) {
            return false;
        }

        if (client.options.hudHidden) {
            return false;
        }

        if (!ClientTemperatureData.isSynchronized()
                || !ClientTemperatureData.isActive()) {
            return false;
        }

        ClientConfig.ScreenEffectsConfig config =
                ClientConfigManager.screenEffects();

        if (!config.enabled) {
            return false;
        }

        if (config.maximumOpacity <= 0.0
                || config.startBelowWarmth <= 0.0) {
            return false;
        }

        return config.frost
                || config.vignette
                || config.colorTint;
    }

    public static boolean shouldRender(
            MinecraftClient client,
            float tickDelta
    ) {
        if (!canRender(client)) {
            return false;
        }

        double warmth =
                ClientTemperatureData.getDisplayedWarmth(tickDelta);

        return warmth
                < ClientConfigManager.screenEffects().startBelowWarmth;
    }
}