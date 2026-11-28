
package dev.frigidus.temperature.environment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.EnvironmentConfig;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class WeatherTemperature {

    private WeatherTemperature() {
    }

    public static double calculate(
            ServerPlayerEntity player
    ) {
        EnvironmentConfig.WeatherConfig config =
                ConfigManager.environment().weather;

        if (!config.enabled) {
            return 0.0;
        }

        World world = player.getWorld();
        BlockPos pos = player.getBlockPos();

        if (!world.isRaining()) {
            return 0.0;
        }

        if (config.requiresSkyExposure
                && !isExposed(player)) {
            return 0.0;
        }

        Biome.Precipitation precipitation = world
                .getBiome(pos)
                .value()
                .getPrecipitation(pos);

        double cooling = switch (precipitation) {
            case RAIN -> config.rainCooling;
            case SNOW -> config.snowfallCooling;
            case NONE -> 0.0;
        };

        if (precipitation != Biome.Precipitation.NONE
                && world.isThundering()) {
            cooling += config.thunderCooling;
        }

        return -cooling;
    }

    public static boolean isExposed(
            ServerPlayerEntity player
    ) {
        World world = player.getWorld();
        BlockPos pos = player.getBlockPos();

        int surfaceHeight = world.getTopY(
                Heightmap.Type.MOTION_BLOCKING,
                pos.getX(),
                pos.getZ()
        );

        return pos.getY() >= surfaceHeight;
    }
}
