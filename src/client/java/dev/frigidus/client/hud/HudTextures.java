package dev.frigidus.client.hud;

import dev.frigidus.Frigidus;
import net.minecraft.util.Identifier;

public final class HudTextures {

    public static final Texture GAUGE_FRAME =
            thermometer("thermometer_frame.png", 44, 13);

    public static final Texture GAUGE_BACKGROUND =
            thermometer("thermometer_gauge_fix_1.png", 40, 9);

    public static final Texture GAUGE_HAND =
            thermometer("thermometer_hand.png", 1, 9);

    public static final Texture COOLING_ICON =
            thermometer("snowflake_icon_8x8.png", 8, 8);

    public static final Texture WARMING_ICON =
            thermometer("flame_icon_8x8.png", 8, 8);

    public static final Texture STABLE_ICON =
            thermometer("temperate_icon.png", 10, 10);

    public static final Texture TEMPERATE_GLASS =
            glassThermometer("temperate_glass.png");

    public static final Texture COLD_GLASS =
            glassThermometer("cold_glass.png");

    public static final Texture FROZEN_GLASS =
            glassThermometer("frozen_glass.png");

    public static final Texture COOLING_OUTLINE =
            glassThermometer("cooling_outline.png");

    public static final Texture COOLING_OUTLINE_SMALL =
            glassThermometer("cooling_small_outline.png");

    public static final Texture HEATING_OUTLINE =
            glassThermometer("heating_outline.png");

    public static final Texture HEATING_OUTLINE_SMALL =
            glassThermometer("heating_small_outline.png");

    private HudTextures() {
    }

    private static Texture thermometer(
            String filename,
            int width,
            int height
    ) {
        return new Texture(
                new Identifier(
                        Frigidus.MOD_ID,
                        "textures/thermometer/" + filename
                ),
                width,
                height
        );
    }

    private static Texture glassThermometer(String filename) {
        return new Texture(
                new Identifier(
                        Frigidus.MOD_ID,
                        "textures/glass_thermometer/" + filename
                ),
                16,
                21
        );
    }

    public record Texture(
            Identifier identifier,
            int width,
            int height
    ) {
    }
}