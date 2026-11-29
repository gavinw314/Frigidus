package dev.frigidus.client.config;

import dev.frigidus.Frigidus;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.ConfigSyntaxValidator;
import dev.frigidus.config.ConfigValidator;

import java.io.IOException;

public final class ClientConfigManager {

    private static volatile ClientConfig current;

    private ClientConfigManager() {
    }

    public static synchronized void initialize() {
        try {
            current = load();

            Frigidus.LOGGER.info(
                    "Frigidus client configuration loaded successfully"
            );
        } catch (IOException | RuntimeException exception) {
            current = new ClientConfig();

            Frigidus.LOGGER.error(
                    "Failed to load Frigidus client configuration. "
                            + "Using default client settings.",
                    exception
            );
        }
    }

    public static synchronized boolean reload() {
        try {
            ClientConfig updated = load();

            current = updated;

            Frigidus.LOGGER.info(
                    "Frigidus client configuration reloaded successfully"
            );

            return true;
        } catch (IOException | RuntimeException exception) {
            Frigidus.LOGGER.error(
                    "Failed to reload Frigidus client configuration. "
                            + "Previous configuration retained.",
                    exception
            );

            return false;
        }
    }

    private static ClientConfig load() throws IOException {
        return ConfigManager.loadFile(
                "client.json",
                ClientConfig.class,
                ClientConfig::new,
                ClientConfigManager::validate
        );
    }

    public static void validate(ClientConfig config) {
        ConfigValidator.requireObject("client", config);

        ConfigValidator.validateVersion(
                "client",
                config.configVersion
        );

        ConfigValidator.requireObject(
                "client.hud",
                config.hud
        );

        ConfigValidator.requireObject(
                "client.screenEffects",
                config.screenEffects
        );

        ConfigSyntaxValidator.hudStyle(
                "client.hud.style",
                config.hud.style
        );

        ConfigValidator.range(
                "client.hud.hideAboveWarmth",
                config.hud.hideAboveWarmth,
                0,
                100
        );

        ConfigValidator.range(
                "client.hud.coolingDisplayDelaySeconds",
                config.hud.coolingDisplayDelaySeconds,
                0,
                300
        );

        ConfigValidator.range(
                "client.hud.scale",
                config.hud.scale,
                0.25,
                4.0
        );

        ConfigValidator.range(
                "client.hud.fadeTicks",
                config.hud.fadeTicks,
                0,
                1200
        );

        ConfigValidator.range(
                "client.screenEffects.startBelowWarmth",
                config.screenEffects.startBelowWarmth,
                0,
                100
        );

        ConfigValidator.range(
                "client.screenEffects.maximumOpacity",
                config.screenEffects.maximumOpacity,
                0,
                1
        );
    }

    public static ClientConfig get() {
        ClientConfig snapshot = current;

        if (snapshot == null) {
            throw new IllegalStateException(
                    "Frigidus client configuration has not been initialized"
            );
        }

        return snapshot;
    }

    public static ClientConfig.HudConfig hud() {
        return get().hud;
    }

    public static ClientConfig.ScreenEffectsConfig screenEffects() {
        return get().screenEffects;
    }
}