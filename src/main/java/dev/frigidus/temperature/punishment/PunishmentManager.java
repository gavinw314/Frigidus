
package dev.frigidus.temperature.punishment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.PunishmentConfig;
import dev.frigidus.temperature.TemperatureManager;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PunishmentManager {

    private static final Map<UUID, PunishmentState> STATES =
            new HashMap<>();

    private static PunishmentConfig lastConfig;

    private PunishmentManager() {
    }

    public static void tick(
            ServerPlayerEntity player,
            long currentTick
    ) {
        PunishmentConfig config = ConfigManager.punishments();

        reconcileConfiguration(config);

        if (!config.enabled
                || !TemperatureManager.isActive(player)) {

            clear(player);
            return;
        }

        UUID uuid = player.getUuid();

        PunishmentState state = STATES.computeIfAbsent(
                uuid,
                ignored -> new PunishmentState()
        );

        double warmth = TemperatureManager.getWarmth(player);

        PunishmentConfig.Stage stage =
                PunishmentStageResolver.resolve(warmth, state);

        if (stage == null) {
            clear(player);
            return;
        }

        state.setActiveStageId(stage.id);

        AttributePunishmentHandler.apply(
                player,
                state,
                stage
        );

        EffectPunishmentHandler.apply(
                player,
                state,
                stage,
                currentTick
        );

        DamagePunishmentHandler.apply(
                player,
                state,
                stage,
                currentTick
        );

        if (!player.isAlive()) {
            clear(player);
        }
    }

    public static String getActiveStageId(
            ServerPlayerEntity player
    ) {
        PunishmentState state = STATES.get(player.getUuid());

        if (state == null) {
            return null;
        }

        return state.getActiveStageId();
    }

    public static PunishmentConfig.Stage getActiveStage(
            ServerPlayerEntity player
    ) {
        String stageId = getActiveStageId(player);

        if (stageId == null) {
            return null;
        }

        for (PunishmentConfig.Stage stage
                : ConfigManager.punishments().stages) {

            if (stage.enabled && stage.id.equals(stageId)) {
                return stage;
            }
        }

        return null;
    }

    public static int getTrackedAttributeCount(
            ServerPlayerEntity player
    ) {
        PunishmentState state = STATES.get(player.getUuid());

        if (state == null) {
            return 0;
        }

        return state.getAppliedAttributes().size();
    }

    public static boolean hasActivePunishment(
            ServerPlayerEntity player
    ) {
        return getActiveStageId(player) != null;
    }

    public static void clear(ServerPlayerEntity player) {
        PunishmentState state = STATES.remove(
                player.getUuid()
        );

        if (state == null) {
            return;
        }

        AttributePunishmentHandler.clear(player, state);
        state.reset();
    }

    public static void resetRuntimeState() {
        STATES.clear();
        lastConfig = null;
    }

    private static void reconcileConfiguration(
            PunishmentConfig config
    ) {
        if (lastConfig == config) {
            return;
        }

        for (PunishmentState state : STATES.values()) {
            state.clearDamageTimers();
            state.setLastEffectRefreshTick(-1L);
        }

        lastConfig = config;
    }
}
