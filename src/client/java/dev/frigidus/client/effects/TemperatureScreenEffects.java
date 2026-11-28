package dev.frigidus.client.effects;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class TemperatureScreenEffects {

    private TemperatureScreenEffects() {
    }

    public static void render(
            DrawContext context,
            float tickDelta
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!ScreenEffectVisibility.shouldRender(client, tickDelta)) {
            return;
        }

        ScreenEffectIntensity.Opacity opacity =
                ScreenEffectIntensity.calculate(tickDelta);

        if (!opacity.isVisible()) {
            return;
        }

        ScreenEffectRenderer.render(
                context,
                client,
                opacity
        );
    }
}