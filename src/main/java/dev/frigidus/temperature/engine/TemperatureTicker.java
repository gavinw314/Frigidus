
package dev.frigidus.temperature.engine;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.GeneralConfig;
import dev.frigidus.temperature.TemperatureManager;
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

    private static final TemperatureCalculation TEST_CALCULATION =
            new TemperatureCalculation(
                    50.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
            );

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

        ServerLifecycleEvents.SERVER_STOPPED.register(
                server -> LAST_UPDATE_TICKS.clear()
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

    private static TemperatureCalculation calculateTemperature(
            ServerPlayerEntity player
    ) {
        return TEST_CALCULATION;
    }
}
