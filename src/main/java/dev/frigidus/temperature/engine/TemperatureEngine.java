
package dev.frigidus.temperature.engine;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.GeneralConfig;
import dev.frigidus.temperature.TemperatureData;
import dev.frigidus.temperature.TemperatureManager;
import net.minecraft.server.network.ServerPlayerEntity;

public final class TemperatureEngine {

    private TemperatureEngine() {
    }

    public static void update(
            ServerPlayerEntity player,
            TemperatureCalculation calculation,
            int elapsedTicks
    ) {
        TemperatureManager.handleDimension(player);

        if (!TemperatureManager.isActive(player)) {
            return;
        }

        if (elapsedTicks <= 0) {
            return;
        }

        GeneralConfig config = ConfigManager.general();
        TemperatureData data = TemperatureManager.getData(player);

        double targetWarmth = calculation.getTargetWarmth();
        double currentWarmth = data.getWarmth();
        double elapsedSeconds = elapsedTicks / 20.0;

        data.setTargetWarmth(targetWarmth);

        double updatedWarmth = approachTarget(
                currentWarmth,
                targetWarmth,
                config.warmingRatePerSecond,
                config.coolingRatePerSecond,
                elapsedSeconds
        );

        data.setWarmth(updatedWarmth);
    }

    private static double approachTarget(
            double current,
            double target,
            double warmingRate,
            double coolingRate,
            double elapsedSeconds
    ) {
        if (current < target) {
            return Math.min(
                    target,
                    current + warmingRate * elapsedSeconds
            );
        }

        if (current > target) {
            return Math.max(
                    target,
                    current - coolingRate * elapsedSeconds
            );
        }

        return current;
    }
}
