package dev.frigidus.client.config;

public final class ClientConfig {

    public int configVersion = 2;
    public boolean insulationTooltips = true;
    public boolean foodWarmthTooltips = true;
    public boolean coldNotifications = true;

    public HudConfig hud = new HudConfig();
    public ScreenEffectsConfig screenEffects = new ScreenEffectsConfig();

    public static final class HudConfig {

        public String style = "glass_thermometer";

        public boolean enabled = true;
        public boolean autoHide = true;
        public boolean showWhenCooling = true;

        public double coolingDisplayDelaySeconds = 8.0;
        public double hideAboveWarmth = 80.0;
        public double scale = 1.0;

        public int offsetX = 0;
        public int offsetY = 0;
        public int fadeTicks = 10;
    }

    public static final class ScreenEffectsConfig {

        public boolean enabled = true;

        public double startBelowWarmth = 60.0;
        public double maximumOpacity = 0.6;

        public boolean vignette = true;
        public boolean frost = true;
        public boolean colorTint = false;
    }
}