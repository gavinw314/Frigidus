
package dev.frigidus.temperature.engine;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.GeneralConfig;
import dev.frigidus.temperature.TemperatureManager;
import dev.frigidus.temperature.block.BlockRuleResolver;
import dev.frigidus.temperature.block.BlockTemperatureScanner;
import dev.frigidus.temperature.environment.BiomeTemperature;
import dev.frigidus.temperature.environment.TimeTemperature;
import dev.frigidus.temperature.environment.WaterTemperature;
import dev.frigidus.temperature.environment.WeatherTemperature;
import dev.frigidus.temperature.insulation.InsulationCalculator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TemperatureTicker {

    private static final Map<UUID, Integer> LAST_UPDATE_TICKS =
            new HashMap<>();

    private TemperatureTicker() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(
                TemperatureTicker::tick
        );

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) ->
                        LAST_UPDATE_TICKS.remove(
                                handler.player.getUuid()
                        )
        );

        ServerLifecycleEvents.SERVER_STARTED.register(
                server -> BlockRuleResolver.clearCache()
        );

        ServerLifecycleEvents.SERVER_STOPPED.register(
                server -> {
                    LAST_UPDATE_TICKS.clear();
                    BlockRuleResolver.clearCache();
                }
        );

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
                (server, resourceManager, success) -> {
                    if (success) {
                        BlockRuleResolver.clearCache();
                    }
                }
        );
    }

    private static void tick(MinecraftServer server) {
        GeneralConfig config = ConfigManager.general();

        int currentTick = server.getTicks();
        int interval = config.updateIntervalTicks;

        for (ServerPlayerEntity player :
                server.getPlayerManager().getPlayerList()) {

            TemperatureManager.handleDimension(player);

            UUID uuid = player.getUuid();

            if (!TemperatureManager.isActive(player)) {
                LAST_UPDATE_TICKS.remove(uuid);
                continue;
            }

            WaterTemperature.tickWetness(player);

            int lastUpdate = LAST_UPDATE_TICKS.computeIfAbsent(
                    uuid,
                    ignored -> currentTick
            );

            int elapsedTicks = currentTick - lastUpdate;

            if (elapsedTicks <= 0) {
                continue;
            }

            int offset = Math.floorMod(
                    uuid.hashCode(),
                    interval
            );

            if (Math.floorMod(currentTick, interval) != offset) {
                continue;
            }

            TemperatureEngine.update(
                    player,
                    calculateTemperature(player),
                    elapsedTicks
            );

            LAST_UPDATE_TICKS.put(uuid, currentTick);
        }
    }

    public static TemperatureCalculation calculateTemperature(
            ServerPlayerEntity player
    ) {
        BlockTemperatureScanner.Result blocks =
                BlockTemperatureScanner.scan(player);

        return new TemperatureCalculation(
                BiomeTemperature.calculate(player),
                WeatherTemperature.calculate(player),
                TimeTemperature.calculate(player),
                WaterTemperature.calculateWaterCooling(player),
                WaterTemperature.calculateWetnessCooling(player),
                blocks.heating(),
                blocks.nearbyCooling(),
                blocks.contactCooling(),
                InsulationCalculator.calculate(player)
        );
    }
}
