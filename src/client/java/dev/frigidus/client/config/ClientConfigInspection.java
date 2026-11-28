package dev.frigidus.client.config;

import dev.frigidus.config.ConfigInspection;

public final class ClientConfigInspection {

    private ClientConfigInspection() {
    }

    public static ConfigInspection.Result inspect() {
        return ConfigInspection.inspect(
                "client.json",
                ClientConfig.class,
                ClientConfigManager::validate
        );
    }
}