package dev.frigidus.temperature.insulation;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.InsulationConfig;
import net.minecraft.server.network.ServerPlayerEntity;

public final class InsulationCalculator {

    private InsulationCalculator() {
    }

    public static double calculate(
            ServerPlayerEntity player
    ) {
        InsulationConfig config =
                ConfigManager.insulation();

        if (!config.enabled) {
            return 0.0;
        }

        double rawInsulation = calculateRaw(player);

        double effectiveInsulation =
                rawInsulation * config.insulationMultiplier;

        return Math.max(
                0.0,
                Math.min(
                        config.maximumInsulation,
                        effectiveInsulation
                )
        );
    }

    public static double calculateRaw(
            ServerPlayerEntity player
    ) {
        if (!ConfigManager.insulation().enabled) {
            return 0.0;
        }

        return calculateEquipment(player)
                + GroundInsulationCalculator.calculate(player);
    }

    public static double calculateEquipment(
            ServerPlayerEntity player
    ) {
        if (!ConfigManager.insulation().enabled) {
            return 0.0;
        }

        double insulation = 0.0;

        for (EquippedItem equipment :
                EquipmentProviderRegistry.collect(player)) {

            insulation +=
                    ItemInsulationCalculator.calculate(equipment);
        }

        return insulation;
    }
}