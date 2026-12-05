package dev.frigidus.network;

import dev.frigidus.Frigidus;
import dev.frigidus.config.ConfigManager;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerClientHandshake {
    private static final Map<UUID, ClientInfo> CLIENTS = new HashMap<>();

    private record ClientInfo(int protocol, String version) {
        boolean compatible() {
            String serverVersion = FabricLoader.getInstance()
                    .getModContainer(Frigidus.MOD_ID)
                    .orElseThrow()
                    .getMetadata()
                    .getVersion()
                    .getFriendlyString();
            return protocol == FrigidusNetworking.PROTOCOL_VERSION
                    && version.equals(serverVersion);
        }
    }

    private static ClientInfo read(PacketByteBuf buffer) {
        try {
            int protocol = buffer.readVarInt();
            String version = buffer.readString(64);
            if (protocol < 0 || !version.matches("[A-Za-z0-9._+\\-]{1,64}") || buffer.isReadable()) return null;
            return new ClientInfo(protocol, version);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    public static void register() {
        ServerLoginConnectionEvents.QUERY_START.register((handler, server, sender, synchronizer) ->
                sender.sendPacket(FrigidusNetworking.LOGIN_HELLO, PacketByteBufs.empty()));
        ServerLoginNetworking.registerGlobalReceiver(FrigidusNetworking.LOGIN_HELLO,
                (server, handler, understood, buffer, synchronizer, sender) -> {
                    ClientInfo info = understood ? read(buffer) : null;
                    var config = ConfigManager.general();
                    String reason = null;
                    if (config.requireClientMod) {
                        if (info == null) reason = understood ? config.incompatibleClientMessage : config.missingClientModMessage;
                        else if (config.requireCompatibleClientVersion && !info.compatible()) reason = config.incompatibleClientMessage;
                    }
                    if (config.logClientHandshakes) {
                        Frigidus.LOGGER.info("Frigidus handshake: {} ({})", info == null ? (understood ? "invalid response" : "no handshake support") : info.version + " / protocol " + info.protocol,
                                reason == null ? "allowed" : "rejected: " + reason);
                    }
                    if (reason != null) {
                        String rejection = reason;
                        synchronizer.waitFor(server.submit(() -> handler.disconnect(Text.literal(rejection))));
                    }
                });
        ServerPlayNetworking.registerGlobalReceiver(FrigidusNetworking.CLIENT_HELLO,
                (server, player, handler, buffer, sender) -> {
                    ClientInfo info = read(buffer);
                    if (info != null) server.execute(() -> {
                        if (server.getPlayerManager().getPlayer(player.getUuid()) == player) CLIENTS.put(player.getUuid(), info);
                    });
                });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> CLIENTS.remove(handler.player.getUuid()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> CLIENTS.clear());
    }

    public static String describe(ServerPlayerEntity player) {
        ClientInfo info = CLIENTS.get(player.getUuid());
        if (info != null) return info.version + " (protocol " + info.protocol + ", " + (info.compatible() ? "compatible" : "incompatible") + ")";
        if (ServerPlayNetworking.canSend(player, FrigidusNetworking.TEMPERATURE_SYNC)) return "Legacy or unverified (version unknown)";
        return "Not detected";
    }
}
