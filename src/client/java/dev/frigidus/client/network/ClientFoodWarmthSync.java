package dev.frigidus.client.network;

import dev.frigidus.Frigidus;
import dev.frigidus.config.EnvironmentConfig;
import dev.frigidus.network.FrigidusNetworking;
import dev.frigidus.network.FoodWarmthSyncPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientFoodWarmthSync {

    private static volatile EnvironmentConfig config;

    private ClientFoodWarmthSync() {
    }

    public static EnvironmentConfig current() {
        return config;
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
                FrigidusNetworking.FOOD_WARMTH_SYNC,
                (client, handler, buffer, responseSender) -> {
                    EnvironmentConfig received;
                    try {
                        received = FoodWarmthSyncPacket.decode(buffer);
                    } catch (RuntimeException exception) {
                        Frigidus.LOGGER.warn(
                                "Rejected invalid food warmth configuration packet: {}",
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
