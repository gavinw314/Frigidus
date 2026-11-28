
package dev.frigidus.event;

import dev.frigidus.temperature.TemperatureManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class PlayerTemperatureEvents {

    private PlayerTemperatureEvents() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> {
                    TemperatureManager.getData(handler.player);
                    TemperatureManager.handleDimension(handler.player);
                }
        );

        ServerPlayerEvents.COPY_FROM.register(
                (oldPlayer, newPlayer, alive) -> {
                    if (alive) {
                        TemperatureManager.copyData(
                                oldPlayer,
                                newPlayer
                        );
                    } else {
                        TemperatureManager.resetAfterDeath(
                                newPlayer
                        );
                    }
                }
        );

        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) -> {
                    TemperatureManager.handleDimension(
                            newPlayer
                    );
                }
        );

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
                (player, origin, destination) -> {
                    TemperatureManager.handleDimension(player);
                }
        );
    }
}
