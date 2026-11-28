package dev.frigidus.client.network;

import dev.frigidus.Frigidus;
import dev.frigidus.client.temperature.ClientTemperatureData;
import dev.frigidus.network.FrigidusNetworking;
import dev.frigidus.network.TemperatureSyncPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientTemperatureSync {

    private ClientTemperatureSync() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
                FrigidusNetworking.TEMPERATURE_SYNC,
                (client, handler, buffer, responseSender) -> {
                    TemperatureSyncPacket packet;

                    try {
                        packet = TemperatureSyncPacket.decode(buffer);
                    } catch (RuntimeException exception) {
                        Frigidus.LOGGER.warn(
                                "Rejected invalid temperature synchronization packet: {}",
                                exception.getMessage()
                        );
                        return;
                    }

                    client.execute(() -> {
                        if (client.getNetworkHandler() != handler) {
                            return;
                        }

                        ClientTemperatureData.apply(packet);
                    });
                }
        );

        ClientPlayConnectionEvents.INIT.register(
                (handler, client) -> ClientTemperatureData.reset()
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> ClientTemperatureData.reset()
        );
    }
}