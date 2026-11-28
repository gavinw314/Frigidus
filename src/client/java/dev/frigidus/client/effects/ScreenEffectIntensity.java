package dev.frigidus.client.effects;

import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.temperature.ClientTemperatureData;
import net.minecraft.util.math.MathHelper;

public final class ScreenEffectIntensity {

    private static final double FROST_WEIGHT = 60.0;
    private static final double VIGNETTE_WEIGHT = 40.0;
    private static final double COLOR_TINT_WEIGHT = 20.0;

    private ScreenEffectIntensity() {
    }

    public static Opacity calculate(float tickDelta) {
        return calculate(
                ClientTemperatureData.getDisplayedWarmth(tickDelta),
                ClientConfigManager.screenEffects()
        );
    }

    public static Opacity calculate(
            double warmth,
            ClientConfig.ScreenEffectsConfig config
    ) {
        if (!config.enabled
                || !Double.isFinite(warmth)
                || config.startBelowWarmth <= 0.0
                || config.maximumOpacity <= 0.0) {
            return Opacity.NONE;
        }

        double threshold = config.startBelowWarmth;

        double severity = MathHelper.clamp(
                (threshold - warmth) / threshold,
                0.0,
                1.0
        );

        double budget = severity * MathHelper.clamp(
                config.maximumOpacity,
                0.0,
                1.0
        );

        if (budget <= 0.0) {
            return Opacity.NONE;
        }

        double frostWeight =
                config.frost ? FROST_WEIGHT : 0.0;

        double vignetteWeight =
                config.vignette ? VIGNETTE_WEIGHT : 0.0;

        double colorTintWeight =
                config.colorTint ? COLOR_TINT_WEIGHT : 0.0;

        double totalWeight =
                frostWeight + vignetteWeight + colorTintWeight;

        if (totalWeight <= 0.0) {
            return Opacity.NONE;
        }

        return new Opacity(
                (float) (budget * frostWeight / totalWeight),
                (float) (budget * vignetteWeight / totalWeight),
                (float) (budget * colorTintWeight / totalWeight)
        );
    }

    public record Opacity(
            float frost,
            float vignette,
            float colorTint
    ) {
        public static final Opacity NONE =
                new Opacity(0.0F, 0.0F, 0.0F);

        public float total() {
            return frost + vignette + colorTint;
        }

        public float combined() {
            return 1.0F
                    - (1.0F - frost)
                    * (1.0F - vignette)
                    * (1.0F - colorTint);
        }

        public boolean isVisible() {
            return total() > 0.0F;
        }
    }
}