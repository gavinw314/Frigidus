package dev.frigidus.temperature.punishment;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.PunishmentConfig;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;


public final class DamagePunishmentHandler {

    private DamagePunishmentHandler() {
    }

    public static void apply(
            ServerPlayerEntity player,
            PunishmentState state,
            PunishmentConfig.Stage stage,
            long currentTick
    ) {
        if (!ConfigManager.punishments().enabled
                || stage == null
                || !stage.enabled) {
            state.clearDamageTimers();
            return;
        }

        for (PunishmentConfig.DamageRule rule : stage.damage) {

            if (!player.isAlive()) {
                return;
            }

            if (!rule.enabled || rule.amount <= 0.0) {
                state.removeDamageTimer(rule.id);
                continue;
            }

            DamageSource source = resolveDamageSource(
                    player,
                    rule.damageType
            );

            if (source == null) {
                state.removeDamageTimer(rule.id);
                continue;
            }

            long lastDamageTick =
                    state.getLastDamageTick(rule.id);

            if (lastDamageTick < 0L) {
                state.setLastDamageTick(
                        rule.id,
                        currentTick
                );
                continue;
            }

            if (currentTick - lastDamageTick
                    < rule.intervalTicks) {
                continue;
            }

            state.setLastDamageTick(
                    rule.id,
                    currentTick
            );

            player.damage(source, (float) rule.amount);
        }
    }

    private static DamageSource resolveDamageSource(
            ServerPlayerEntity player,
            String damageTypeId
    ) {
        Identifier id = Identifier.tryParse(damageTypeId);

        if (id == null) {
            return null;
        }

        Registry<DamageType> registry =
                player.getWorld()
                        .getRegistryManager()
                        .get(RegistryKeys.DAMAGE_TYPE);

        RegistryKey<DamageType> key = RegistryKey.of(
                RegistryKeys.DAMAGE_TYPE,
                id
        );

        RegistryEntry<DamageType> entry =
                registry.getEntry(key).orElse(null);

        if (entry == null) {
            return null;
        }

        return new DamageSource(entry);
    }
}
