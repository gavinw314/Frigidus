package dev.frigidus.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

public final class ConfigBackup {

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final Set<String> CONFIG_FILES = Set.of(
            "general.json", "environment.json", "blocks.json",
            "insulation.json", "punishments.json", "client.json"
    );

    private ConfigBackup() {
    }

    public static Path create(Path original) throws IOException {
        Path directory = backupDirectory();
        Files.createDirectories(directory);

        String name = original.getFileName()
                + "." + LocalDateTime.now().format(TIMESTAMP)
                + "." + UUID.randomUUID() + ".bak";
        Path backup = directory.resolve(name);
        Files.copy(original, backup);
        return backup;
    }

    public static void organizeLegacy() throws IOException {
        Path directory = ConfigManager.getConfigDirectory();
        Files.createDirectories(directory);
        Path backups = backupDirectory();
        Files.createDirectories(backups);

        try (Stream<Path> entries = Files.list(directory)) {
            for (Path path : entries.toList()) {
                if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                String filename = path.getFileName().toString();
                boolean legacy = false;
                for (String config : CONFIG_FILES) {
                    if (filename.matches(java.util.regex.Pattern.quote(config)
                            + "\\.v1-[0-9]+\\.bak")) {
                        legacy = true;
                        break;
                    }
                }
                if (!legacy) {
                    continue;
                }
                Path destination = backups.resolve(filename);
                if (Files.exists(destination)) {
                    destination = backups.resolve(filename + "." + UUID.randomUUID() + ".bak");
                }
                Files.move(path, destination);
            }
        }
    }

    private static Path backupDirectory() {
        return ConfigManager.getConfigDirectory().resolve("backups");
    }
}
