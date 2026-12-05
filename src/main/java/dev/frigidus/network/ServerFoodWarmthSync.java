package dev.frigidus.network;

import dev.frigidus.Frigidus;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.EnvironmentConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerFoodWarmthSync {

    private static final Map<UUID, EnvironmentConfig> SENT_CONFIGS = new HashMap<>();

    private ServerFoodWarmthSync() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) {
                return;
            }

            EnvironmentConfig current = ConfigManager.environment();
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                UUID id = player.getUuid();
                if (!ServerPlayNetworking.canSend(player, FrigidusNetworking.FOOD_WARMTH_SYNC)) {
                    SENT_CONFIGS.remove(id);
                    continue;
                }

                if (SENT_CONFIGS.get(id) == current) {
                    continue;
                }

                try {
                    ServerPlayNetworking.send(
                            player,
                            FrigidusNetworking.FOOD_WARMTH_SYNC,
                            FoodWarmthSyncPacket.encode(current)
                    );
                    SENT_CONFIGS.put(id, current);
                } catch (RuntimeException exception) {
                    Frigidus.LOGGER.warn("Unable to synchronize food warmth configuration", exception);
                }
            }
        });

        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> SENT_CONFIGS.remove(handler.player.getUuid())
        );
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> SENT_CONFIGS.remove(handler.player.getUuid())
        );
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SENT_CONFIGS.clear());
    }
}
