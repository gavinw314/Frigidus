
package dev.frigidus.temperature.punishment;

import dev.frigidus.temperature.TemperatureManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PunishmentTicker {

    private static long currentTick = 0L;

    private PunishmentTicker() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(
                PunishmentTicker::tick
        );

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> {
                    PunishmentManager.clear(handler.player);
                    ColdNotifications.remove(handler.player);
                }
        );

        ServerPlayerEvents.COPY_FROM.register(
                (oldPlayer, newPlayer, alive) ->
                        PunishmentManager.clear(oldPlayer)
        );

        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) ->
                        PunishmentManager.clear(newPlayer)
        );

        ServerEntityWorldChangeEvents
                .AFTER_PLAYER_CHANGE_WORLD.register(
                        (player, origin, destination) -> {
                            if (!TemperatureManager.isActive(player)) {
                                PunishmentManager.clear(player);
                            }
                        }
                );

        ServerLifecycleEvents.SERVER_STARTED.register(
                server -> reset()
        );

        ServerLifecycleEvents.SERVER_STOPPING.register(
                PunishmentTicker::clearAllPlayers
        );

        ServerLifecycleEvents.SERVER_STOPPED.register(
                server -> reset()
        );
    }

    private static void tick(MinecraftServer server) {
        currentTick++;

        for (ServerPlayerEntity player
                : server.getPlayerManager().getPlayerList()) {

            PunishmentManager.tick(
                    player,
                    currentTick
            );
            ColdNotifications.tick(player, currentTick);
        }
    }

    private static void clearAllPlayers(
            MinecraftServer server
    ) {
        for (ServerPlayerEntity player
                : server.getPlayerManager().getPlayerList()) {

            PunishmentManager.clear(player);
        }
    }

    private static void reset() {
        currentTick = 0L;
        PunishmentManager.resetRuntimeState();
        ColdNotifications.reset();
    }
}
