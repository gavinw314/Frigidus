
package dev.frigidus.temperature.environment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.EnvironmentConfig;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

public final class TimeTemperature {

    private TimeTemperature() {
    }

    public static double calculate(
            ServerPlayerEntity player
    ) {
        EnvironmentConfig.TimeConfig config =
                ConfigManager.environment().time;

        if (!config.enabled) {
            return 0.0;
        }

        World world = player.getWorld();

        if (!world.getDimension().hasSkyLight()
                || world.getDimension().hasFixedTime()) {
            return 0.0;
        }

        if (config.requiresSkyExposure
                && !WeatherTemperature.isExposed(player)) {
            return 0.0;
        }

        long time = Math.floorMod(
                world.getTimeOfDay(),
                24000L
        );

        boolean night = time >= 13000
                && time < 23000;

        return night
                ? -config.nightCooling
                : config.dayWarming;
    }
}
