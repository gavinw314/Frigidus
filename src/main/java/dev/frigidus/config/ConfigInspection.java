package dev.frigidus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public final class ConfigInspection {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private ConfigInspection() {
    }

    public static List<Result> inspectServer() {
        return List.of(
                inspect(
                        "general.json",
                        GeneralConfig.class,
                        ConfigValidator::validate
                ),
                inspect(
                        "environment.json",
                        EnvironmentConfig.class,
                        ConfigValidator::validate
                ),
                inspect(
                        "blocks.json",
                        BlockConfig.class,
                        ConfigValidator::validate
                ),
                inspect(
                        "insulation.json",
                        InsulationConfig.class,
                        ConfigValidator::validate
                ),
                inspect(
                        "punishments.json",
                        PunishmentConfig.class,
                        ConfigValidator::validate
                )
        );
    }

    public static <T> Result inspect(
            String filename,
            Class<T> type,
            Consumer<T> validator
    ) {
        Path path = ConfigManager.getConfigDirectory()
                .resolve(filename);

        try {
            if (Files.notExists(path)) {
                return new Result(
                        filename,
                        Status.MISSING,
                        "Configuration file does not exist"
                );
            }

            T config;

            try (
                    Reader reader = Files.newBufferedReader(
                            path,
                            StandardCharsets.UTF_8
                    );

                    JsonReader jsonReader = new JsonReader(reader)
            ) {
                jsonReader.setLenient(false);

                config = GSON.getAdapter(type).read(jsonReader);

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

            validator.accept(config);

            return new Result(
                    filename,
                    Status.VALID,
                    "Configuration is valid"
            );

        } catch (IOException | RuntimeException exception) {
            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = exception.getClass().getSimpleName();
            }

            return new Result(
                    filename,
                    Status.INVALID,
                    message
            );
        }
    }

    public enum Status {
        VALID,
        INVALID,
        MISSING
    }

    public record Result(
            String filename,
            Status status,
            String message
    ) {
        public boolean isValid() {
            return status == Status.VALID;
        }

        public boolean isInvalid() {
            return status == Status.INVALID;
        }

        public boolean isMissing() {
            return status == Status.MISSING;
        }
    }
}