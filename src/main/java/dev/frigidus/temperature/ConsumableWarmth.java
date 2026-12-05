package dev.frigidus.temperature;

import dev.frigidus.config.EnvironmentConfig.ConsumablesConfig;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.UseAction;

public final class ConsumableWarmth {
    private ConsumableWarmth() {
    }

    public static boolean isConsumable(ItemStack stack) {
        return stack.isFood() || stack.getUseAction() == UseAction.EAT
                || stack.getUseAction() == UseAction.DRINK;
    }

    public static double itemWarmth(ItemStack stack, ConsumablesConfig config) {
        return config.enabled ? config.items.getOrDefault(
                Registries.ITEM.getId(stack.getItem()).toString(), 0.0) : 0.0;
    }

    public static double effectWarmth(StatusEffectInstance effect, ConsumablesConfig config) {
        if (!config.effectsEnabled) return 0.0;
        var id = Registries.STATUS_EFFECT.getId(effect.getEffectType());
        return id == null ? 0.0 : config.effects.getOrDefault(id.toString(), 0.0);
    }

    public static double declaredWarmth(ItemStack stack, ConsumablesConfig config, boolean guaranteedOnly) {
        double warmth = itemWarmth(stack, config);
        var food = stack.getItem().getFoodComponent();
        if (food != null && config.effectsEnabled) {
            for (var entry : food.getStatusEffects()) {
                if (entry.getFirst() != null && entry.getSecond() > 0.0F
                        && (!guaranteedOnly || entry.getSecond() >= 1.0F)) {
                    warmth = Math.max(warmth, effectWarmth(entry.getFirst(), config));
                }
            }
        }
        return warmth;
    }
}
