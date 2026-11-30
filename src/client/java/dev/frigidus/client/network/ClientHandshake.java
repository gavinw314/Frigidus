package dev.frigidus.client.network;

import dev.frigidus.Frigidus;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.network.FrigidusNetworking;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import java.util.concurrent.CompletableFuture;

public final class ClientHandshake {
    private static PacketByteBuf hello() {
        String version = FabricLoader.getInstance().getModContainer(Frigidus.MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
        return PacketByteBufs.create().writeVarInt(FrigidusNetworking.PROTOCOL_VERSION).writeString(version, 64);
    }

    public static void register() {
        ClientLoginNetworking.registerGlobalReceiver(FrigidusNetworking.LOGIN_HELLO,
                (client, handler, buffer, listener) -> CompletableFuture.completedFuture(hello()));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (ClientPlayNetworking.canSend(FrigidusNetworking.CLIENT_HELLO)) sender.sendPacket(FrigidusNetworking.CLIENT_HELLO, hello());
        });
        ClientPlayNetworking.registerGlobalReceiver(FrigidusNetworking.COLD_NOTICE, (client, handler, buffer, sender) -> {
            String message;
            try {
                message = buffer.readString(256);
                if (buffer.isReadable()) return;
            } catch (RuntimeException ex) {
                return;
            }
            client.execute(() -> {
                if (client.getNetworkHandler() == handler && client.player != null && ClientConfigManager.get().coldNotifications) {
                    client.player.sendMessage(Text.literal(message), true);
                }
            });
        });
    }
}
