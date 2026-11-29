package dev.frigidus.client.hud;

import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.temperature.ClientTemperatureData;
import net.minecraft.client.MinecraftClient;

public final class HudVisibility {

    private static final int MAX_COOLING_TICKS = 6000;

    private static int coolingTicks = 0;

    private HudVisibility() {
    }

    public static void tick(MinecraftClient client) {
        if (client == null
                || client.player == null
                || client.world == null
                || !client.player.isAlive()
                || !ClientTemperatureData.isSynchronized()
                || !ClientTemperatureData.isActive()
                || !ClientTemperatureData.isCooling()) {
            reset();
            return;
        }

        if (coolingTicks < MAX_COOLING_TICKS) {
            coolingTicks++;
        }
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
                && isCoolingDelaySatisfied();
    }

    public static int getCoolingTicks() {
        return coolingTicks;
    }

    public static double getCoolingSeconds() {
        return coolingTicks / 20.0;
    }

    public static int getRequiredCoolingTicks() {
        return (int) Math.ceil(
                ClientConfigManager.hud()
                        .coolingDisplayDelaySeconds * 20.0
        );
    }

    public static boolean isCoolingDelaySatisfied() {
        return ClientTemperatureData.isSynchronized()
                && ClientTemperatureData.isActive()
                && ClientTemperatureData.isCooling()
                && coolingTicks >= getRequiredCoolingTicks();
    }

    public static void reset() {
        coolingTicks = 0;
    }
}