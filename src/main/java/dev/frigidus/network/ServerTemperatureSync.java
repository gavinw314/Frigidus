package dev.frigidus.network;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureData;
import dev.frigidus.temperature.TemperatureManager;
import dev.frigidus.temperature.punishment.PunishmentManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerTemperatureSync {

    private static final long HEARTBEAT_INTERVAL_TICKS = 100L;

    private static final Map<UUID, SyncState> SYNC_STATES =
            new HashMap<>();

    private static long currentTick = 0L;

    private ServerTemperatureSync() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(
                ServerTemperatureSync::tick
        );

        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) ->
                        invalidate(handler.player)
        );

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) ->
                        invalidate(handler.player)
        );

        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) ->
                        invalidate(newPlayer)
        );

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
                (player, origin, destination) ->
                        invalidate(player)
        );

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
                (server, resourceManager, success) -> {
                    if (success) {
                        invalidateAll();
                    }
                }
        );

        ServerLifecycleEvents.SERVER_STARTED.register(
                server -> reset()
        );

        ServerLifecycleEvents.SERVER_STOPPED.register(
                server -> reset()
        );
    }

    private static void tick(MinecraftServer server) {
        currentTick++;

        for (ServerPlayerEntity player :
                server.getPlayerManager().getPlayerList()) {
            synchronize(player);
        }
    }

    public static void synchronize(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();

        if (!ServerPlayNetworking.canSend(
                player,
                FrigidusNetworking.TEMPERATURE_SYNC
        )) {
            SYNC_STATES.remove(playerId);
            return;
        }

        TemperatureSyncPacket packet = createPacket(player);
        SyncState previousState = SYNC_STATES.get(playerId);

        boolean changed = previousState == null
                || !packet.equals(previousState.packet());

        boolean heartbeatDue = previousState == null
                || currentTick - previousState.lastSentTick()
                >= HEARTBEAT_INTERVAL_TICKS;

        if (!changed && !heartbeatDue) {
            return;
        }

        PacketByteBuf buffer = PacketByteBufs.create();

        packet.encode(buffer);

        ServerPlayNetworking.send(
                player,
                FrigidusNetworking.TEMPERATURE_SYNC,
                buffer
        );

        SYNC_STATES.put(
                playerId,
                new SyncState(packet, currentTick)
        );
    }

    public static void invalidate(ServerPlayerEntity player) {
        SYNC_STATES.remove(player.getUuid());
    }

    public static void invalidateAll() {
        SYNC_STATES.clear();
    }

    private static TemperatureSyncPacket createPacket(
            ServerPlayerEntity player
    ) {
        TemperatureData data = TemperatureManager.getData(player);

        boolean active = TemperatureManager.isActive(player);

        byte trend = resolveTrend(data, active);

        String punishmentStage = active
                ? PunishmentManager.getActiveStageId(player)
                : null;

        if (punishmentStage == null) {
            punishmentStage = "";
        }

        if (punishmentStage.length()
                > TemperatureSyncPacket.MAX_STAGE_ID_LENGTH) {
            punishmentStage = punishmentStage.substring(
                    0,
                    TemperatureSyncPacket.MAX_STAGE_ID_LENGTH
            );
        }

        return new TemperatureSyncPacket(
                FrigidusNetworking.PROTOCOL_VERSION,
                data.getWarmth(),
                data.getTargetWarmth(),
                trend,
                active,
                punishmentStage,
                ConfigManager.general().updateIntervalTicks
        );
    }

    private static byte resolveTrend(
            TemperatureData data,
            boolean active
    ) {
        if (!active) {
            return TemperatureSyncPacket.STABLE;
        }

        if (data.isCooling()) {
            return TemperatureSyncPacket.COOLING;
        }

        if (data.isWarming()) {
            return TemperatureSyncPacket.WARMING;
        }

        return TemperatureSyncPacket.STABLE;
    }

    private static void reset() {
        SYNC_STATES.clear();
        currentTick = 0L;
    }

    private record SyncState(
            TemperatureSyncPacket packet,
            long lastSentTick
    ) {
    }
}