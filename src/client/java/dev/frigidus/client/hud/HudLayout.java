package dev.frigidus.client.hud;

import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class HudLayout {

    public static final int GAUGE_WIDTH = 66;
    public static final int GAUGE_HEIGHT = 20;

    public static final int GAUGE_BACKGROUND_WIDTH = 60;
    public static final int GAUGE_BACKGROUND_HEIGHT = 14;

    public static final int GAUGE_HAND_WIDTH = 1;
    public static final int GAUGE_HAND_HEIGHT = 14;

    public static final int GAUGE_ICON_WIDTH = 12;
    public static final int GAUGE_ICON_HEIGHT = 12;

    public static final int GLASS_WIDTH = 16;
    public static final int GLASS_HEIGHT = 21;

    private HudLayout() {
    }

    public static GaugeLayout calculateGauge(
            MinecraftClient client
    ) {
        ClientConfig.HudConfig config = ClientConfigManager.hud();

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        double scale = config.scale;

        int frameWidth = scaled(GAUGE_WIDTH, scale);
        int frameHeight = scaled(GAUGE_HEIGHT, scale);

        int frameX = screenWidth / 2
                - 127
                - frameWidth
                + config.offsetX;

        int frameY = screenHeight
                - frameHeight
                - 1
                + config.offsetY;

        int backgroundX = frameX + scaled(3, scale);
        int backgroundY = frameY + scaled(3, scale);

        int backgroundWidth = scaled(
                GAUGE_BACKGROUND_WIDTH,
                scale
        );

        int backgroundHeight = scaled(
                GAUGE_BACKGROUND_HEIGHT,
                scale
        );

        int handWidth = scaled(GAUGE_HAND_WIDTH, scale);
        int handHeight = scaled(GAUGE_HAND_HEIGHT, scale);

        int iconWidth = scaled(GAUGE_ICON_WIDTH, scale);
        int iconHeight = scaled(GAUGE_ICON_HEIGHT, scale);

        int iconX = frameX + (frameWidth - iconWidth) / 2;
        int iconY = frameY - iconHeight - scaled(1, scale);

        return new GaugeLayout(
                new Bounds(
                        frameX,
                        frameY,
                        frameWidth,
                        frameHeight
                ),
                new Bounds(
                        backgroundX,
                        backgroundY,
                        backgroundWidth,
                        backgroundHeight
                ),
                new Bounds(
                        backgroundX,
                        backgroundY,
                        handWidth,
                        handHeight
                ),
                new Bounds(
                        iconX,
                        iconY,
                        iconWidth,
                        iconHeight
                )
        );
    }

    public static Bounds calculateGlass(
            MinecraftClient client
    ) {
        ClientConfig.HudConfig config = ClientConfigManager.hud();

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int width = scaled(GLASS_WIDTH, config.scale);
        int height = scaled(GLASS_HEIGHT, config.scale);

        int x = screenWidth / 2
                - width / 2
                + config.offsetX;

        int y = screenHeight
                - 48
                - height / 2
                + config.offsetY;

        return new Bounds(x, y, width, height);
    }

    public static Bounds calculateGaugeHand(
            GaugeLayout layout,
            double warmth
    ) {
        double fraction = MathHelper.clamp(
                warmth / 100.0,
                0.0,
                1.0
        );

        Bounds background = layout.background();
        Bounds hand = layout.hand();

        int travel = Math.max(
                0,
                background.width() - hand.width()
        );

        int x = background.x()
                + (int) Math.round(travel * fraction);

        return new Bounds(
                x,
                hand.y(),
                hand.width(),
                hand.height()
        );
    }

    private static int scaled(int value, double scale) {
        return Math.max(
                1,
                (int) Math.round(value * scale)
        );
    }

    public record Bounds(
            int x,
            int y,
            int width,
            int height
    ) {
    }

    public record GaugeLayout(
            Bounds frame,
            Bounds background,
            Bounds hand,
            Bounds icon
    ) {
    }
}