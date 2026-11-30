package dev.frigidus.temperature.punishment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.network.FrigidusNetworking;
import dev.frigidus.temperature.TemperatureManager;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

final class ColdNotifications {
    private record State(String stage, long lastNotice) {}
    private static final Map<UUID, State> STATES = new HashMap<>();

    static void tick(ServerPlayerEntity player, long tick) {
        var config = ConfigManager.punishments().notifications;
        if (!config.enabled || !TemperatureManager.isActive(player)) {
            remove(player);
            return;
        }
        String stage = PunishmentManager.getActiveStageId(player);
        State previous = STATES.getOrDefault(player.getUuid(), new State(null, -72000));
        if (Objects.equals(stage, previous.stage)) return;
        long last = previous.lastNotice;
        if ((stage != null || config.notifyOnRecovery) && tick - last >= config.cooldownTicks) {
            String message = stage == null ? "Frigidus: You are warming up." : "Frigidus: Cold stage: " + stage;
            if (message.length() > 256) message = message.substring(0, 256);
            if (ServerPlayNetworking.canSend(player, FrigidusNetworking.COLD_NOTICE)) {
                ServerPlayNetworking.send(player, FrigidusNetworking.COLD_NOTICE, PacketByteBufs.create().writeString(message, 256));
            } else {
                player.sendMessage(Text.literal(message), true);
            }
            last = tick;
        }
        STATES.put(player.getUuid(), new State(stage, last));
    }

    static void remove(ServerPlayerEntity player) { STATES.remove(player.getUuid()); }
    static void reset() { STATES.clear(); }
}
