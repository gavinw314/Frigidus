package dev.frigidus.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.temperature.ClientTemperatureData;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class TemperatureHud implements HudRenderCallback {

    @Override
    public void onHudRender(
            DrawContext context,
            float tickDelta
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!HudVisibility.canRender(client)) {
            HudAnimation.reset();
            return;
        }

        float opacity = HudAnimation.getOpacity(tickDelta);

        if (opacity <= 0.0F) {
            return;
        }

        double warmth =
                ClientTemperatureData.getDisplayedWarmth(tickDelta);

        context.draw();
        context.getMatrices().push();

        try {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            context.setShaderColor(
                    1.0F,
                    1.0F,
                    1.0F,
                    opacity
            );

            String style = ClientConfigManager.hud().style;

            if ("gauge".equals(style)) {
                renderGauge(context, client, warmth);
            } else {
                renderGlass(context, client, warmth);
            }

            context.draw();
        } finally {
            context.setShaderColor(
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F
            );

            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();

            context.getMatrices().pop();
        }
    }

    private static void renderGauge(
            DrawContext context,
            MinecraftClient client,
            double warmth
    ) {
        HudLayout.GaugeLayout layout =
                HudLayout.calculateGauge(client);

        HudLayout.Bounds hand =
                HudLayout.calculateGaugeHand(layout, warmth);

        drawTexture(
                context,
                HudTextures.GAUGE_BACKGROUND,
                layout.background()
        );

        drawTexture(
                context,
                HudTextures.GAUGE_HAND,
                hand
        );

        drawTexture(
                context,
                HudTextures.GAUGE_FRAME,
                layout.frame()
        );

        HudTextures.Texture icon = HudTextures.STABLE_ICON;

        if (ClientTemperatureData.isCooling()) {
            icon = HudTextures.COOLING_ICON;
        } else if (ClientTemperatureData.isWarming()) {
            icon = HudTextures.WARMING_ICON;
        }

        drawTexture(
                context,
                icon,
                layout.icon()
        );
    }

    private static void renderGlass(
            DrawContext context,
            MinecraftClient client,
            double warmth
    ) {
        HudLayout.Bounds bounds =
                HudLayout.calculateGlass(client);

        HudTextures.Texture texture;

        if (warmth < 40.0) {
            texture = HudTextures.FROZEN_GLASS;
        } else if (warmth < 80.0) {
            texture = HudTextures.COLD_GLASS;
        } else {
            texture = HudTextures.TEMPERATE_GLASS;
        }

        drawTexture(
                context,
                texture,
                bounds
        );

        if (ClientTemperatureData.isCooling()) {
            drawTexture(
                    context,
                    HudTextures.COOLING_OUTLINE_SMALL,
                    bounds
            );
        } else if (ClientTemperatureData.isWarming()) {
            drawTexture(
                    context,
                    HudTextures.HEATING_OUTLINE_SMALL,
                    bounds
            );
        }
    }

    private static void drawTexture(
            DrawContext context,
            HudTextures.Texture texture,
            HudLayout.Bounds bounds
    ) {
        context.drawTexture(
                texture.identifier(),
                bounds.x(),
                bounds.y(),
                bounds.width(),
                bounds.height(),
                0.0F,
                0.0F,
                texture.width(),
                texture.height(),
                texture.width(),
                texture.height()
        );
    }
}