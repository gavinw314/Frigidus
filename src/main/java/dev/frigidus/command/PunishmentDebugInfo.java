package dev.frigidus.command;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.PunishmentConfig;
import dev.frigidus.temperature.TemperatureManager;
import dev.frigidus.temperature.punishment.PunishmentManager;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Formatting;

import java.util.Locale;
import java.util.function.Consumer;

public final class PunishmentDebugInfo {

    private PunishmentDebugInfo() {
    }

    public static void append(
            ServerPlayerEntity player,
            Consumer<Text> output
    ) {
        PunishmentConfig config = ConfigManager.punishments();

        PunishmentConfig.Stage stage =
                PunishmentManager.getActiveStage(player);

        output.accept(
                Text.literal("=== Punishments ===")
                        .formatted(Formatting.AQUA, Formatting.BOLD)
        );

        output.accept(Text.literal(
                "Punishments enabled: " + config.enabled
        ));

        output.accept(Text.literal(
                "Punishments eligible: "
                        + (config.enabled
                        && TemperatureManager.isActive(player))
        ));

        output.accept(Text.literal(
                "Active punishment stage: "
                        + (stage == null ? "none" : stage.id)
        ));

        output.accept(Text.literal(
                "Tracked attribute modifiers: "
                        + PunishmentManager.getTrackedAttributeCount(player)
        ));

        if (stage == null) {
            return;
        }

        double recoveryThreshold = Math.min(
                100.0,
                stage.threshold + config.recoveryHysteresis
        );

        output.accept(Text.literal(String.format(
                Locale.ROOT,
                "Activation threshold: below %.2f%%",
                stage.threshold
        )));

        output.accept(Text.literal(String.format(
                Locale.ROOT,
                "Recovery threshold: %.2f%%",
                recoveryThreshold
        )));

        appendAttributes(player, stage, output);
        appendEffects(player, stage, output);
        appendDamage(stage, output);
    }

    private static void appendAttributes(
            ServerPlayerEntity player,
            PunishmentConfig.Stage stage,
            Consumer<Text> output
    ) {
        output.accept(
                Text.literal("--- Attributes ---")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
        );

        int count = 0;

        for (PunishmentConfig.AttributeRule rule
                : stage.attributes) {

            if (!rule.enabled || rule.amount == 0.0) {
                continue;
            }

            count++;

            Identifier id = Identifier.tryParse(rule.attribute);

            EntityAttribute attribute = id == null
                    ? null
                    : Registries.ATTRIBUTE
                    .getOrEmpty(id)
                    .orElse(null);

            EntityAttributeInstance instance = attribute == null
                    ? null
                    : player.getAttributeInstance(attribute);

            output.accept(Text.literal(String.format(
                    Locale.ROOT,
                    "%s: %+.4f (%s)",
                    rule.attribute,
                    rule.amount,
                    rule.operation
            )));

            if (instance == null) {
                output.accept(Text.literal(
                        "Attribute unavailable"
                ));

                continue;
            }

            output.accept(Text.literal(String.format(
                    Locale.ROOT,
                    "Base value: %.4f | Effective value: %.4f",
                    instance.getBaseValue(),
                    instance.getValue()
            )));
        }

        if (count == 0) {
            output.accept(Text.literal("None configured"));
        }
    }

    private static void appendEffects(
            ServerPlayerEntity player,
            PunishmentConfig.Stage stage,
            Consumer<Text> output
    ) {
        output.accept(
                Text.literal("--- Status Effects ---")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
        );

        int count = 0;

        for (PunishmentConfig.EffectRule rule : stage.effects) {

            if (!rule.enabled) {
                continue;
            }

            count++;

            output.accept(Text.literal(
                    rule.effect
                            + " | Configured level: "
                            + (rule.amplifier + 1)
            ));

            Identifier id = Identifier.tryParse(rule.effect);

            StatusEffect effect = id == null
                    ? null
                    : Registries.STATUS_EFFECT
                    .getOrEmpty(id)
                    .orElse(null);

            if (effect == null) {
                output.accept(Text.literal(
                        "Effect unavailable"
                ));

                continue;
            }

            StatusEffectInstance instance =
                    player.getStatusEffect(effect);

            if (instance == null) {
                output.accept(Text.literal(
                        "Currently active: false"
                ));

                continue;
            }

            String duration = instance.isInfinite()
                    ? "infinite"
                    : String.format(
                    Locale.ROOT,
                    "%.2fs",
                    instance.getDuration() / 20.0
            );

            output.accept(Text.literal(
                    "Actual level: "
                            + (instance.getAmplifier() + 1)
                            + " | Remaining: "
                            + duration
            ));
        }

        if (count == 0) {
            output.accept(Text.literal("None configured"));
        }
    }

    private static void appendDamage(
            PunishmentConfig.Stage stage,
            Consumer<Text> output
    ) {
        output.accept(
                Text.literal("--- Direct Damage ---")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
        );

        if (stage.damage.isEmpty()) {
            output.accept(Text.literal("None configured"));
            return;
        }

        for (PunishmentConfig.DamageRule rule : stage.damage) {

            output.accept(Text.literal(
                    rule.id
                            + ": "
                            + (rule.enabled ? "enabled" : "disabled")
            ));

            output.accept(Text.literal(String.format(
                    Locale.ROOT,
                    "Amount: %.2f HP | Interval: %d ticks",
                    rule.amount,
                    rule.intervalTicks
            )));

            output.accept(Text.literal(
                    "Damage type: " + rule.damageType
            ));
        }
    }
}
