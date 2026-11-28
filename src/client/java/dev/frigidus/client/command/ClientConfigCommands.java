package dev.frigidus.client.command;

import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigInspection;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.command.ConfigCommandFeedback;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.ConfigReset;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.io.IOException;
import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class ClientConfigCommands {

    private ClientConfigCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) ->
                        dispatcher.register(
                                literal("frigidus")
                                        .then(literal("client")
                                                .then(literal("reload")
                                                        .executes(context ->
                                                                reload(context.getSource())
                                                        )
                                                )

                                                .then(literal("config")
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
                                                                        requestConfirmation(context.getSource())
                                                                )
                                                                .then(literal("confirm")
                                                                        .executes(context ->
                                                                                reset(context.getSource())
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                        )
        );
    }

    private static int reload(FabricClientCommandSource source) {
        if (ClientConfigManager.reload()) {
            source.sendFeedback(
                    Text.literal(
                            "Frigidus client configuration reloaded successfully."
                    ).formatted(Formatting.GREEN)
            );

            return 1;
        }

        source.sendError(
                Text.literal(
                        "Failed to reload Frigidus client configuration. "
                                + "Previous configuration retained. Check the client log."
                )
        );

        return 0;
    }

    private static int validate(FabricClientCommandSource source) {
        return ConfigCommandFeedback.sendValidationResults(
                "Frigidus Client Configuration",
                List.of(ClientConfigInspection.inspect()),
                source::sendFeedback
        );
    }

    private static int path(FabricClientCommandSource source) {
        source.sendFeedback(
                Text.literal("Client configuration file: ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(
                                        ConfigManager.getConfigDirectory()
                                                .resolve("client.json")
                                                .toAbsolutePath()
                                                .normalize()
                                                .toString()
                                ).formatted(Formatting.WHITE)
                        )
        );

        return 1;
    }

    private static int requestConfirmation(
            FabricClientCommandSource source
    ) {
        source.sendFeedback(
                Text.literal(
                        "This will restore client.json to its default configuration."
                ).formatted(Formatting.YELLOW)
        );

        source.sendFeedback(
                Text.literal(
                        "Your existing client configuration will be backed up."
                ).formatted(Formatting.GRAY)
        );

        source.sendFeedback(
                Text.literal(
                        "To confirm, execute:"
                ).formatted(Formatting.GRAY)
        );

        source.sendFeedback(
                Text.literal(
                        "/frigidus client config reset confirm"
                ).formatted(Formatting.AQUA)
        );

        return 1;
    }

    private static int reset(FabricClientCommandSource source) {
        try {
            ConfigReset.Result result = ConfigReset.reset(
                    "client.json",
                    ClientConfig::new,
                    ClientConfigManager::validate
            );

            source.sendFeedback(
                    Text.literal(
                            "Successfully reset client.json to defaults."
                    ).formatted(Formatting.GREEN)
            );

            if (result.hasBackup()) {
                source.sendFeedback(
                        Text.literal("Backup saved to: ")
                                .formatted(Formatting.GRAY)
                                .append(
                                        Text.literal(
                                                result.backupPath()
                                                        .toAbsolutePath()
                                                        .normalize()
                                                        .toString()
                                        ).formatted(Formatting.WHITE)
                                )
                );
            } else {
                source.sendFeedback(
                        Text.literal(
                                "No previous client configuration existed."
                        ).formatted(Formatting.GRAY)
                );
            }

            source.sendFeedback(
                    Text.literal(
                            "Active client configuration has not changed."
                    ).formatted(Formatting.YELLOW)
            );

            source.sendFeedback(
                    Text.literal(
                            "Execute /frigidus client reload to apply the restored defaults."
                    ).formatted(Formatting.AQUA)
            );

            return 1;

        } catch (IOException | RuntimeException exception) {
            source.sendError(
                    Text.literal(
                            "Failed to reset client configuration: "
                                    + exception.getMessage()
                    )
            );

            return 0;
        }
    }
}
