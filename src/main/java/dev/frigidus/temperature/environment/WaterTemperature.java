
package dev.frigidus.temperature.environment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.EnvironmentConfig;
import dev.frigidus.temperature.TemperatureData;
import dev.frigidus.temperature.TemperatureManager;
import net.minecraft.server.network.ServerPlayerEntity;

public final class WaterTemperature {

    private WaterTemperature() {
    }

    public static void tickWetness(
            ServerPlayerEntity player
    ) {
        EnvironmentConfig.WaterConfig config =
                ConfigManager.environment().water;

        TemperatureData data =
                TemperatureManager.getData(player);

        int duration = getDurationTicks(config);

        if (!config.enabled || duration == 0) {
            data.setWetnessTicks(0);
            return;
        }

        if (player.isTouchingWater()
                || player.isSubmergedInWater()) {
            data.setWetnessTicks(duration);
            return;
        }

        data.setWetnessTicks(
                Math.min(data.getWetnessTicks(), duration)
        );

        data.reduceWetnessTicks(1);
    }

    public static double calculateWaterCooling(
            ServerPlayerEntity player
    ) {
        EnvironmentConfig.WaterConfig config =
                ConfigManager.environment().water;

        if (!config.enabled) {
            return 0.0;
        }

        if (player.isSubmergedInWater()) {
            return -config.submergedCooling;
        }

        if (player.isTouchingWater()) {
            return -config.touchingWaterCooling;
        }

        return 0.0;
    }

    public static double calculateWetnessCooling(
            ServerPlayerEntity player
    ) {
        EnvironmentConfig.WaterConfig config =
                ConfigManager.environment().water;

        if (!config.enabled
                || player.isTouchingWater()
                || player.isSubmergedInWater()) {
            return 0.0;
        }

        int duration = getDurationTicks(config);

        if (duration == 0) {
            return 0.0;
        }

        TemperatureData data =
                TemperatureManager.getData(player);

        double wetness = Math.min(
                1.0,
                (double) data.getWetnessTicks() / duration
        );

        return -config.maximumWetnessCooling * wetness;
    }

    private static int getDurationTicks(
            EnvironmentConfig.WaterConfig config
    ) {
        return (int) Math.min(
                Integer.MAX_VALUE,
                Math.ceil(config.wetnessDurationSeconds * 20.0)
        );
    }
}
