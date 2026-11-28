package dev.frigidus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ConfigReset {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static final Set<String> ALLOWED_FILES = Set.of(
            "general.json",
            "environment.json",
            "blocks.json",
            "insulation.json",
            "punishments.json",
            "client.json"
    );

    private ConfigReset() {
    }

    public static synchronized <T> Result reset(
            String filename,
            Supplier<T> defaults,
            Consumer<T> validator
    ) throws IOException {
        if (!ALLOWED_FILES.contains(filename)) {
            throw new IllegalArgumentException(
                    "Unsupported configuration file: " + filename
            );
        }

        T config = defaults.get();

        validator.accept(config);

        Path directory = ConfigManager.getConfigDirectory();

        Files.createDirectories(directory);

        Path path = directory.resolve(filename);
        Path backup = null;

        String json = GSON.toJson(config)
                + System.lineSeparator();

        Path temporary = Files.createTempFile(
                directory,
                filename,
                ".tmp"
        );

        try {
            Files.writeString(
                    temporary,
                    json,
                    StandardCharsets.UTF_8
            );

            if (!Files.notExists(path)) {
                backup = createBackup(path);
            }

            replaceFile(temporary, path);

            return new Result(
                    filename,
                    path,
                    backup
            );

        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static Path createBackup(
            Path original
    ) throws IOException {
        Path directory = ConfigManager.getConfigDirectory()
                .resolve("backups");

        Files.createDirectories(directory);

        String timestamp = LocalDateTime.now()
                .format(TIMESTAMP_FORMAT);

        String backupName = original.getFileName()
                + "."
                + timestamp
                + "."
                + UUID.randomUUID()
                + ".bak";

        Path backup = directory.resolve(backupName);

        Files.copy(original, backup);

        return backup;
    }

    private static void replaceFile(
            Path temporary,
            Path destination
    ) throws IOException {
        try {
            Files.move(
                    temporary,
                    destination,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(
                    temporary,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    public record Result(
            String filename,
            Path configurationPath,
            Path backupPath
    ) {
        public boolean hasBackup() {
            return backupPath != null;
        }
    }
}