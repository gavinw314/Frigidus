
package dev.frigidus.temperature.environment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.EnvironmentConfig;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.biome.Biome;

public final class BiomeTemperature {

    private BiomeTemperature() {
    }

    public static double calculate(
            ServerPlayerEntity player
    ) {
        EnvironmentConfig.BiomeConfig config =
                ConfigManager.environment().biome;

        if (!config.enabled) {
            return 100.0;
        }

        RegistryEntry<Biome> biome = player.getWorld()
                .getBiome(player.getBlockPos());

        String biomeId = biome.getKey()
                .map(key -> key.getValue().toString())
                .orElse("");

        Double override = config.overrides.get(biomeId);

        if (override != null) {
            return override;
        }

        double temperature = biome.value().getTemperature();

        return temperature * config.temperatureMultiplier
                + config.temperatureOffset;
    }
}
