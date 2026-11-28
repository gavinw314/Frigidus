package dev.frigidus.command;

import dev.frigidus.config.BlockConfig;
import dev.frigidus.config.ConfigInspection;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.ConfigReset;
import dev.frigidus.config.ConfigValidator;
import dev.frigidus.config.EnvironmentConfig;
import dev.frigidus.config.GeneralConfig;
import dev.frigidus.config.InsulationConfig;
import dev.frigidus.config.PunishmentConfig;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.io.IOException;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static net.minecraft.server.command.CommandManager.literal;

public final class ServerConfigCommands {

    private ServerConfigCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) ->
                        dispatcher.register(
                                literal("frigidus")
                                        .then(literal("config")
                                                .requires(source ->
                                                        source.hasPermissionLevel(2)
                                                )

                                                .then(literal("validate")
                                                        .executes(context ->
                                                                validate(context.getSource())
                                                        )
                                                )

                                                .then(literal("path")
                                                        .executes(context ->
                                                                path(context.getSource())
                                                        )
                                                )

                                                .then(literal("reset")
                                                        .executes(context ->
                                                                showResetHelp(context.getSource())
                                                        )

                                                        .then(literal("general")
                                                                .executes(context ->
                                                                        requestConfirmation(
                                                                                context.getSource(),
                                                                                "general"
                                                                        )
                                                                )
                                                                .then(literal("confirm")
                                                                        .executes(context ->
                                                                                reset(
                                                                                        context.getSource(),
                                                                                        "general.json",
                                                                                        GeneralConfig::new,
                                                                                        ConfigValidator::validate
                                                                                )
                                                                        )
                                                                )
                                                        )

                                                        .then(literal("environment")
                                                                .executes(context ->
                                                                        requestConfirmation(
                                                                                context.getSource(),
                                                                                "environment"
                                                                        )
                                                                )
                                                                .then(literal("confirm")
                                                                        .executes(context ->
                                                                                reset(
                                                                                        context.getSource(),
                                                                                        "environment.json",
                                                                                        EnvironmentConfig::new,
                                                                                        ConfigValidator::validate
                                                                                )
                                                                        )
                                                                )
                                                        )

                                                        .then(literal("blocks")
                                                                .executes(context ->
                                                                        requestConfirmation(
                                                                                context.getSource(),
                                                                                "blocks"
                                                                        )
                                                                )
                                                                .then(literal("confirm")
                                                                        .executes(context ->
                                                                                reset(
                                                                                        context.getSource(),
                                                                                        "blocks.json",
                                                                                        BlockConfig::new,
                                                                                        ConfigValidator::validate
                                                                                )
                                                                        )
                                                                )
                                                        )

                                                        .then(literal("insulation")
                                                                .executes(context ->
                                                                        requestConfirmation(
                                                                                context.getSource(),
                                                                                "insulation"
                                                                        )
                                                                )
                                                                .then(literal("confirm")
                                                                        .executes(context ->
                                                                                reset(
                                                                                        context.getSource(),
                                                                                        "insulation.json",
                                                                                        InsulationConfig::new,
                                                                                        ConfigValidator::validate
                                                                                )
                                                                        )
                                                                )
                                                        )

                                                        .then(literal("punishments")
                                                                .executes(context ->
                                                                        requestConfirmation(
                                                                                context.getSource(),
                                                                                "punishments"
                                                                        )
                                                                )
                                                                .then(literal("confirm")
                                                                        .executes(context ->
                                                                                reset(
                                                                                        context.getSource(),
                                                                                        "punishments.json",
                                                                                        PunishmentConfig::new,
                                                                                        ConfigValidator::validate
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                        )
        );
    }

    private static int validate(ServerCommandSource source) {
        return ConfigCommandFeedback.sendValidationResults(
                "Frigidus Server Configuration",
                ConfigInspection.inspectServer(),
                message -> source.sendFeedback(
                        () -> message,
                        false
                )
        );
    }

    private static int path(ServerCommandSource source) {
        source.sendFeedback(
                () -> Text.literal("Server configuration directory: ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(
                                        ConfigManager.getConfigDirectory()
                                                .toAbsolutePath()
                                                .normalize()
                                                .toString()
                                ).formatted(Formatting.WHITE)
                        ),
                false
        );

        return 1;
    }

    private static int showResetHelp(
            ServerCommandSource source
    ) {
        source.sendFeedback(
                () -> Text.literal("=== Frigidus Configuration Reset ===")
                        .formatted(Formatting.AQUA, Formatting.BOLD),
                false
        );

        source.sendFeedback(
                () -> Text.literal(
                        "Available configurations:"
                ).formatted(Formatting.GRAY),
                false
        );

        for (String name : new String[]{
                "general",
                "environment",
                "blocks",
                "insulation",
                "punishments"
        }) {
            source.sendFeedback(
                    () -> Text.literal(
                            "/frigidus config reset " + name
                    ).formatted(Formatting.WHITE),
                    false
            );
        }

        source.sendFeedback(
                () -> Text.literal(
                        "Existing configuration files will be backed up before resetting."
                ).formatted(Formatting.YELLOW),
                false
        );

        return 1;
    }

    private static int requestConfirmation(
            ServerCommandSource source,
            String name
    ) {
        source.sendFeedback(
                () -> Text.literal(
                        "This will restore " + name
                                + ".json to its default configuration."
                ).formatted(Formatting.YELLOW),
                false
        );

        source.sendFeedback(
                () -> Text.literal(
                        "Your existing configuration will be backed up."
                ).formatted(Formatting.GRAY),
                false
        );

        source.sendFeedback(
                () -> Text.literal(
                        "To confirm, execute:"
                ).formatted(Formatting.GRAY),
                false
        );

        source.sendFeedback(
                () -> Text.literal(
                        "/frigidus config reset "
                                + name
                                + " confirm"
                ).formatted(Formatting.AQUA),
                false
        );

        return 1;
    }

    private static <T> int reset(
            ServerCommandSource source,
            String filename,
            Supplier<T> defaults,
            Consumer<T> validator
    ) {
        try {
            ConfigReset.Result result = ConfigReset.reset(
                    filename,
                    defaults,
                    validator
            );

            source.sendFeedback(
                    () -> Text.literal(
                            "Successfully reset "
                                    + result.filename()
                                    + " to defaults."
                    ).formatted(Formatting.GREEN),
                    true
            );

            if (result.hasBackup()) {
                source.sendFeedback(
                        () -> Text.literal("Backup saved to: ")
                                .formatted(Formatting.GRAY)
                                .append(
                                        Text.literal(
                                                result.backupPath()
                                                        .toAbsolutePath()
                                                        .normalize()
                                                        .toString()
                                        ).formatted(Formatting.WHITE)
                                ),
                        false
                );
            } else {
                source.sendFeedback(
                        () -> Text.literal(
                                "No previous configuration existed."
                        ).formatted(Formatting.GRAY),
                        false
                );
            }

            source.sendFeedback(
                    () -> Text.literal(
                            "Active configuration has not changed."
                    ).formatted(Formatting.YELLOW),
                    false
            );

            source.sendFeedback(
                    () -> Text.literal(
                            "Execute /frigidus reload to apply the restored defaults."
                    ).formatted(Formatting.AQUA),
                    false
            );

            return 1;

        } catch (IOException | RuntimeException exception) {
            source.sendError(
                    Text.literal(
                            "Failed to reset "
                                    + filename
                                    + ": "
                                    + exception.getMessage()
                    )
            );

            return 0;
        }
    }
}