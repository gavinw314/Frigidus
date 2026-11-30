package dev.frigidus.client.network;

import dev.frigidus.Frigidus;
import dev.frigidus.config.InsulationConfig;
import dev.frigidus.network.FrigidusNetworking;
import dev.frigidus.network.InsulationSyncPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientInsulationSync {

    private static volatile InsulationConfig config;

    private ClientInsulationSync() {
    }

    public static InsulationConfig current() {
        return config;
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
                FrigidusNetworking.INSULATION_SYNC,
                (client, handler, buffer, responseSender) -> {
                    InsulationConfig received;
                    try {
                        received = InsulationSyncPacket.decode(buffer);
                    } catch (RuntimeException exception) {
                        Frigidus.LOGGER.warn(
                                "Rejected invalid insulation configuration packet: {}",
                                exception.getMessage()
                        );
                        return;
                    }

                    client.execute(() -> {
                        if (client.getNetworkHandler() == handler) {
                            config = received;
                        }
                    });
                }
        );

        ClientPlayConnectionEvents.INIT.register((handler, client) -> config = null);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> config = null);
    }
}
