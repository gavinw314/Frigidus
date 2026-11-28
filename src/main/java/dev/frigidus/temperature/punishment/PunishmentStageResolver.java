package dev.frigidus.temperature.punishment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.PunishmentConfig;

public final class PunishmentStageResolver {

    private PunishmentStageResolver() {
    }

    public static PunishmentConfig.Stage resolve(
            double warmth,
            PunishmentState state
    ) {
        PunishmentConfig config = ConfigManager.punishments();

        if (!config.enabled || !Double.isFinite(warmth)) {
            return null;
        }

        warmth = Math.max(0.0, Math.min(100.0, warmth));

        PunishmentConfig.Stage candidate =
                findMostSevereStage(warmth, config);

        PunishmentConfig.Stage current =
                findStageById(state.getActiveStageId(), config);

        if (current == null) {
            return candidate;
        }

        if (candidate != null
                && candidate.threshold < current.threshold) {
            return candidate;
        }

        double recoveryThreshold = Math.min(
                100.0,
                current.threshold + config.recoveryHysteresis
        );

        if (warmth < recoveryThreshold) {
            return current;
        }

        return candidate;
    }

    private static PunishmentConfig.Stage findMostSevereStage(
            double warmth,
            PunishmentConfig config
    ) {
        PunishmentConfig.Stage selected = null;

        for (PunishmentConfig.Stage stage : config.stages) {
            if (!stage.enabled) {
                continue;
            }

            if (warmth >= stage.threshold) {
                continue;
            }

            if (selected == null
                    || stage.threshold < selected.threshold) {
                selected = stage;
            }
        }

        return selected;
    }

    private static PunishmentConfig.Stage findStageById(
            String stageId,
            PunishmentConfig config
    ) {
        if (stageId == null) {
            return null;
        }

        for (PunishmentConfig.Stage stage : config.stages) {
            if (stage.enabled && stage.id.equals(stageId)) {
                return stage;
            }
        }

        return null;
    }
}
