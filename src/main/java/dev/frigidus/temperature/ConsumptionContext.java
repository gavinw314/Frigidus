package dev.frigidus.temperature;

import dev.frigidus.config.EnvironmentConfig.ConsumablesConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ConsumptionContext implements AutoCloseable {
    private static final ThreadLocal<ConsumptionContext> CURRENT = new ThreadLocal<>();
    private final ConsumptionContext previous;
    private final ServerPlayerEntity player;
    private final ConsumablesConfig config;
    private double warmth;

    private ConsumptionContext(ServerPlayerEntity player, ConsumablesConfig config, double warmth) {
        this.previous = CURRENT.get();
        this.player = player;
        this.config = config;
        this.warmth = warmth;
        CURRENT.set(this);
    }

    public static ConsumptionContext open(ServerPlayerEntity player, ConsumablesConfig config, double warmth) {
        return new ConsumptionContext(player, config, warmth);
    }

    public static void record(LivingEntity entity, StatusEffectInstance effect) {
        var context = CURRENT.get();
        if (context != null && context.player == entity) {
            context.warmth = Math.max(context.warmth, ConsumableWarmth.effectWarmth(effect, context.config));
        }
    }

    public double warmth() {
        return warmth;
    }

    @Override
    public void close() {
        if (previous == null) CURRENT.remove();
        else CURRENT.set(previous);
    }
}
