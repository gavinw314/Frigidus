package dev.frigidus.network;

import dev.frigidus.Frigidus;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.InsulationConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerInsulationSync {

    private static final Map<UUID, InsulationConfig> SENT_CONFIGS = new HashMap<>();

    private ServerInsulationSync() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) {
                return;
            }

            InsulationConfig current = ConfigManager.insulation();
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                UUID id = player.getUuid();
                if (!ServerPlayNetworking.canSend(player, FrigidusNetworking.INSULATION_SYNC)) {
                    SENT_CONFIGS.remove(id);
                    continue;
                }

                if (SENT_CONFIGS.get(id) == current) {
                    continue;
                }

                try {
                    ServerPlayNetworking.send(
                            player,
                            FrigidusNetworking.INSULATION_SYNC,
                            InsulationSyncPacket.encode(current)
                    );
                    SENT_CONFIGS.put(id, current);
                } catch (RuntimeException exception) {
                    Frigidus.LOGGER.warn("Unable to synchronize insulation configuration", exception);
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
