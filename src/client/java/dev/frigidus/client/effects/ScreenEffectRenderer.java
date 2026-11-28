package dev.frigidus.client.effects;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class ScreenEffectRenderer {

    private ScreenEffectRenderer() {
    }

    public static void render(
            DrawContext context,
            MinecraftClient client,
            ScreenEffectIntensity.Opacity opacity
    ) {
        if (!opacity.isVisible()) {
            return;
        }

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        context.draw();
        context.getMatrices().push();

        try {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            if (opacity.colorTint() > 0.0F) {
                renderColorTint(
                        context,
                        width,
                        height,
                        opacity.colorTint()
                );
            }

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);

            if (opacity.vignette() > 0.0F) {
                renderVignette(
                        context,
                        width,
                        height,
                        opacity.vignette()
                );
            }

            if (opacity.frost() > 0.0F) {
                renderFrost(
                        context,
                        width,
                        height,
                        opacity.frost()
                );
            }

        } finally {
            RenderSystem.setShaderColor(
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F
            );

            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();

            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();

            context.getMatrices().pop();
        }
    }

    private static void renderFrost(
            DrawContext context,
            int width,
            int height,
            float opacity
    ) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        RenderSystem.setShaderColor(
                1.0F,
                1.0F,
                1.0F,
                opacity
        );

        drawFullscreenTexture(
                context,
                ScreenEffectTextures.FROST,
                width,
                height
        );
    }

    private static void renderVignette(
            DrawContext context,
            int width,
            int height,
            float opacity
    ) {
        RenderSystem.enableBlend();

        RenderSystem.blendFuncSeparate(
                GlStateManager.SrcFactor.ZERO,
                GlStateManager.DstFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SrcFactor.ZERO,
                GlStateManager.DstFactor.ONE
        );

        RenderSystem.setShaderColor(
                opacity,
                opacity,
                opacity,
                1.0F
        );

        drawFullscreenTexture(
                context,
                ScreenEffectTextures.VIGNETTE,
                width,
                height
        );

        RenderSystem.defaultBlendFunc();

        RenderSystem.setShaderColor(
                1.0F,
                1.0F,
                1.0F,
                1.0F
        );
    }

    private static void renderColorTint(
            DrawContext context,
            int width,
            int height,
            float opacity
    ) {
        RenderSystem.setShaderColor(
                1.0F,
                1.0F,
                1.0F,
                1.0F
        );

        int alpha = (int) (opacity * 255.0F);

        int color = (alpha << 24)
                | ScreenEffectTextures.COLOR_TINT;

        context.fill(
                0,
                0,
                width,
                height,
                color
        );

        context.draw();
    }

    private static void drawFullscreenTexture(
            DrawContext context,
            Identifier texture,
            int width,
            int height
    ) {
        RenderSystem.setShaderTexture(0, texture);

        RenderSystem.setShader(
                GameRenderer::getPositionTexProgram
        );

        Matrix4f matrix = context.getMatrices()
                .peek()
                .getPositionMatrix();

        BufferBuilder buffer =
                Tessellator.getInstance().getBuffer();

        buffer.begin(
                VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_TEXTURE
        );

        buffer.vertex(matrix, 0, height, 0)
                .texture(0.0F, 1.0F)
                .next();

        buffer.vertex(matrix, width, height, 0)
                .texture(1.0F, 1.0F)
                .next();

        buffer.vertex(matrix, width, 0, 0)
                .texture(1.0F, 0.0F)
                .next();

        buffer.vertex(matrix, 0, 0, 0)
                .texture(0.0F, 0.0F)
                .next();

        BufferRenderer.drawWithGlobalProgram(
                buffer.end()
        );
    }
}