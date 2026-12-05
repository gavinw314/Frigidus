
package dev.frigidus.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.fabricmc.loader.api.FabricLoader;
import dev.frigidus.Frigidus;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final Path CONFIG_DIRECTORY = FabricLoader
            .getInstance()
            .getConfigDir()
            .resolve("frigidus");

    private static volatile ConfigSnapshot current;

    private ConfigManager() {
    }

    public record ConfigSnapshot(
            GeneralConfig general,
            EnvironmentConfig environment,
            BlockConfig blocks,
            InsulationConfig insulation,
            PunishmentConfig punishments
    ) {
    }

    public static synchronized void initialize() {
        try {
            current = loadAll();

            Frigidus.LOGGER.info(
                    "Frigidus configuration loaded successfully"
            );
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Failed to initialize Frigidus configuration",
                    exception
            );
        }
    }

    public static synchronized boolean reload() {
        try {
            ConfigSnapshot updated = loadAll();

            current = updated;

            Frigidus.LOGGER.info(
                    "Frigidus configuration reloaded successfully"
            );

            return true;
        } catch (IOException | RuntimeException exception) {
            Frigidus.LOGGER.error(
                    "Failed to reload Frigidus configuration. "
                            + "Previous configuration retained.",
                    exception
            );

            return false;
        }
    }

    private static ConfigSnapshot loadAll() throws IOException {
        try {
            ConfigBackup.organizeLegacy();
        } catch (IOException exception) {
            Frigidus.LOGGER.warn("Unable to organize legacy Frigidus backups", exception);
        }
        GeneralConfig general = loadFile(
                "general.json",
                GeneralConfig.class,
                GeneralConfig::new,
                ConfigValidator::validate
        );

        EnvironmentConfig environment = loadFile(
                "environment.json",
                EnvironmentConfig.class,
                EnvironmentConfig::new,
                ConfigValidator::validate
        );

        BlockConfig blocks = loadFile(
                "blocks.json",
                BlockConfig.class,
                BlockConfig::new,
                ConfigValidator::validate
        );

        InsulationConfig insulation = loadFile(
                "insulation.json",
                InsulationConfig.class,
                InsulationConfig::new,
                ConfigValidator::validate
        );

        PunishmentConfig punishments = loadFile(
                "punishments.json",
                PunishmentConfig.class,
                PunishmentConfig::new,
                ConfigValidator::validate
        );

        return new ConfigSnapshot(
                general,
                environment,
                blocks,
                insulation,
                punishments
        );
    }

    public static synchronized <T> T loadFile(
            String filename,
            Class<T> type,
            Supplier<T> defaults,
            Consumer<T> validator
    ) throws IOException {
        Files.createDirectories(CONFIG_DIRECTORY);

        Path path = CONFIG_DIRECTORY.resolve(filename);

        try {
            if (Files.notExists(path)) {
                T config = defaults.get();

                validator.accept(config);
                writeNewFile(path, config);

                Frigidus.LOGGER.info(
                        "Generated Frigidus configuration: {}",
                        filename
                );

                return config;
            }

            T config;
            JsonObject original;

            try (
                    Reader reader = Files.newBufferedReader(
                            path,
                            StandardCharsets.UTF_8
                    );

                    JsonReader jsonReader = new JsonReader(reader)
            ) {
                jsonReader.setLenient(false);

                original = GSON.getAdapter(JsonObject.class).read(jsonReader);
                config = GSON.fromJson(original, type);

                if (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                    throw new IllegalArgumentException(
                            "Unexpected content after JSON object"
                    );
                }
            }

            if (config == null) {
                throw new IllegalArgumentException(
                        "Configuration must not be null"
                );
            }

            if (original == null) {
                throw new IllegalArgumentException("Configuration must be an object");
            }
            int version = original.has("configVersion") ? original.get("configVersion").getAsInt() : 1;
            ConfigValidator.validateVersion(filename, version);
            validator.accept(config);
            JsonObject updatedJson = original.deepCopy();
            fillMissing(updatedJson, GSON.toJsonTree(config).getAsJsonObject());
            if (filename.equals("general.json")
                    && updatedJson.has("missingClientModMessage")
                    && updatedJson.get("missingClientModMessage").getAsString()
                            .equals("This server requires Frigidus (v0.3.1 or newer). https://github.com/gavinw314/Frigidus/releases")) {
                updatedJson.addProperty("missingClientModMessage",
                        "This server requires Frigidus v0.3.2. https://github.com/gavinw314/Frigidus/releases");
            }
            if (version == 1) {
                updatedJson.addProperty("configVersion", 2);
            }
            if (!updatedJson.equals(original)) {
                T updated = GSON.fromJson(updatedJson, type);
                validator.accept(updated);
                Path backup = ConfigBackup.create(path);
                writeNewFile(path, updatedJson);
                Frigidus.LOGGER.info("Updated {} configuration; backup: {}", filename, backup);
                return updated;
            }
            return config;
        } catch (IOException | RuntimeException exception) {
            throw new IOException(
                    "Failed to load configuration file: "
                            + path + " - " + exception.getMessage(),
                    exception
            );
        }
    }

    private static void fillMissing(JsonObject target, JsonObject defaults) {
        for (var entry : defaults.entrySet()) {
            JsonElement existing = target.get(entry.getKey());
            if (existing == null) {
                target.add(entry.getKey(), entry.getValue().deepCopy());
            } else if (existing.isJsonObject() && entry.getValue().isJsonObject()) {
                fillMissing(existing.getAsJsonObject(), entry.getValue().getAsJsonObject());
            }
        }
    }

    private static void writeNewFile(
            Path path,
            Object config
    ) throws IOException {
        Path temporary = Files.createTempFile(
                path.getParent(),
                path.getFileName().toString(),
                ".tmp"
        );

        try {
            Files.writeString(
                    temporary,
                    GSON.toJson(config) + System.lineSeparator(),
                    StandardCharsets.UTF_8
            );

            try {
                Files.move(
                        temporary,
                        path,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static ConfigSnapshot get() {
        ConfigSnapshot snapshot = current;

        if (snapshot == null) {
            throw new IllegalStateException(
                    "Frigidus configuration has not been initialized"
            );
        }

        return snapshot;
    }

    public static GeneralConfig general() {
        return get().general();
    }

    public static EnvironmentConfig environment() {
        return get().environment();
    }

    public static BlockConfig blocks() {
        return get().blocks();
    }

    public static InsulationConfig insulation() {
        return get().insulation();
    }

    public static PunishmentConfig punishments() {
        return get().punishments();
    }

    public static Path getConfigDirectory() {
        return CONFIG_DIRECTORY;
    }
}
