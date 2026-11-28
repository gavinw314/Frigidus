
package dev.frigidus.temperature.punishment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.PunishmentConfig;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class EffectPunishmentHandler {

    private EffectPunishmentHandler() {
    }

    public static void apply(
            ServerPlayerEntity player,
            PunishmentState state,
            PunishmentConfig.Stage stage,
            long currentTick
    ) {
        PunishmentConfig config = ConfigManager.punishments();

        if (!config.enabled
                || stage == null
                || !stage.enabled) {
            return;
        }

        if (!state.shouldRefreshEffects(
                currentTick,
                config.effectRefreshIntervalTicks
        )) {
            return;
        }

        for (PunishmentConfig.EffectRule rule : stage.effects) {
            if (!rule.enabled) {
                continue;
            }

            applyEffect(
                    player,
                    rule,
                    config.effectDurationTicks
            );
        }

        state.setLastEffectRefreshTick(currentTick);
    }

    private static void applyEffect(
            ServerPlayerEntity player,
            PunishmentConfig.EffectRule rule,
            int durationTicks
    ) {
        Identifier effectId = Identifier.tryParse(rule.effect);

        if (effectId == null) {
            return;
        }

        StatusEffect effect = Registries.STATUS_EFFECT
                .getOrEmpty(effectId)
                .orElse(null);

        if (effect == null) {
            return;
        }

        StatusEffectInstance existing =
                player.getStatusEffect(effect);

        if (existing != null) {
            if (existing.getAmplifier() > rule.amplifier) {
                return;
            }

            if (existing.getAmplifier() == rule.amplifier
                    && (existing.isInfinite()
                    || existing.getDuration() >= durationTicks)) {
                return;
            }
        }

        StatusEffectInstance instance =
                new StatusEffectInstance(
                        effect,
                        durationTicks,
                        rule.amplifier,
                        rule.ambient,
                        rule.showParticles,
                        rule.showIcon
                );

        player.addStatusEffect(instance);
    }
}
