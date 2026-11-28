
package dev.frigidus.temperature;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.GeneralConfig;
import net.minecraft.server.network.ServerPlayerEntity;

public final class TemperatureManager {

    private TemperatureManager() {
    }

    public static TemperatureData getData(
            ServerPlayerEntity player
    ) {
        return ((TemperatureHolder) player)
                .frigidus$getTemperatureData();
    }

    public static double getWarmth(
            ServerPlayerEntity player
    ) {
        return getData(player).getWarmth();
    }

    public static void setWarmth(
            ServerPlayerEntity player,
            double warmth
    ) {
        getData(player).setWarmth(warmth);
    }

    public static void addWarmth(
            ServerPlayerEntity player,
            double amount
    ) {
        getData(player).addWarmth(amount);
    }

    public static void resetWarmth(
            ServerPlayerEntity player
    ) {
        getData(player).reset(
                ConfigManager.general().initialWarmth
        );
    }

    public static void restoreFullWarmth(
            ServerPlayerEntity player
    ) {
        getData(player).reset(
                TemperatureData.MAX_WARMTH
        );
    }

    public static void resetAfterDeath(
            ServerPlayerEntity player
    ) {
        getData(player).reset(
                ConfigManager.general().deathWarmth
        );
    }

    public static boolean isDimensionDisabled(
            ServerPlayerEntity player
    ) {
        String dimension = player.getWorld()
                .getRegistryKey()
                .getValue()
                .toString();

        return ConfigManager.general()
                .disabledDimensions
                .contains(dimension);
    }

    public static boolean isExempt(
            ServerPlayerEntity player
    ) {
        GeneralConfig config = ConfigManager.general();

        if (config.ignoreCreativePlayers
                && player.isCreative()) {
            return true;
        }

        return config.ignoreSpectators
                && player.isSpectator();
    }

    public static boolean isActive(
            ServerPlayerEntity player
    ) {
        return ConfigManager.general().enabled
                && player.isAlive()
                && !isDimensionDisabled(player)
                && !isExempt(player);
    }

    public static void handleDimension(
            ServerPlayerEntity player
    ) {
        GeneralConfig config = ConfigManager.general();

        if (config.enabled
                && config.restoreWarmthInDisabledDimensions
                && isDimensionDisabled(player)) {
            restoreFullWarmth(player);
        }
    }

    public static void copyData(
            ServerPlayerEntity oldPlayer,
            ServerPlayerEntity newPlayer
    ) {
        TemperatureData oldData = getData(oldPlayer);
        TemperatureData newData = getData(newPlayer);

        newData.reset(oldData.getWarmth());
        newData.setTargetWarmth(oldData.getTargetWarmth());
        newData.setWetnessTicks(oldData.getWetnessTicks());
    }
}
