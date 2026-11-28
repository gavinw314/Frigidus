package dev.frigidus.client.hud;

import dev.frigidus.client.config.ClientConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class HudAnimation {

    private static float opacity = 0.0F;
    private static float previousOpacity = 0.0F;

    private HudAnimation() {
    }

    public static void tick(MinecraftClient client) {
        if (!HudVisibility.canRender(client)) {
            reset();
            return;
        }

        previousOpacity = opacity;

        float targetOpacity = HudVisibility.shouldShow(client)
                ? 1.0F
                : 0.0F;

        int fadeTicks = ClientConfigManager.hud().fadeTicks;

        if (fadeTicks <= 0) {
            opacity = targetOpacity;
            previousOpacity = targetOpacity;
            return;
        }

        float step = 1.0F / fadeTicks;

        if (opacity < targetOpacity) {
            opacity = Math.min(
                    opacity + step,
                    targetOpacity
            );
        } else if (opacity > targetOpacity) {
            opacity = Math.max(
                    opacity - step,
                    targetOpacity
            );
        }

        if (Math.abs(opacity - targetOpacity) < 0.000001F) {
            opacity = targetOpacity;
        }
    }

    public static float getOpacity(float tickDelta) {
        return MathHelper.clamp(
                MathHelper.lerp(
                        MathHelper.clamp(tickDelta, 0.0F, 1.0F),
                        previousOpacity,
                        opacity
                ),
                0.0F,
                1.0F
        );
    }

    public static float getOpacity() {
        return opacity;
    }

    public static boolean isVisible(float tickDelta) {
        return getOpacity(tickDelta) > 0.0F;
    }

    public static boolean isAnimating() {
        return opacity > 0.0F && opacity < 1.0F;
    }

    public static void reset() {
        opacity = 0.0F;
        previousOpacity = 0.0F;
    }
}