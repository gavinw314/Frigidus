package dev.frigidus.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class FrigidusCommands {

    private FrigidusCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) ->
                        dispatcher.register(
                                literal("frigidus")

                                        .then(literal("temperature")

                                                .then(literal("get")
                                                        .executes(context -> getWarmth(
                                                                context.getSource(),
                                                                List.of(context.getSource().getPlayerOrThrow())
                                                        ))
                                                        .then(argument("players", EntityArgumentType.players())
                                                                .requires(source -> source.hasPermissionLevel(2))
                                                                .executes(context -> getWarmth(
                                                                        context.getSource(),
                                                                        EntityArgumentType.getPlayers(context, "players")
                                                                ))
                                                        )
                                                )

                                                .then(literal("set")
                                                        .requires(source -> source.hasPermissionLevel(2))
                                                        .then(argument("warmth", DoubleArgumentType.doubleArg(0, 100))
                                                                .executes(context -> setWarmth(
                                                                        context.getSource(),
                                                                        List.of(context.getSource().getPlayerOrThrow()),
                                                                        DoubleArgumentType.getDouble(context, "warmth")
                                                                ))
                                                                .then(argument("players", EntityArgumentType.players())
                                                                        .executes(context -> setWarmth(
                                                                                context.getSource(),
                                                                                EntityArgumentType.getPlayers(context, "players"),
                                                                                DoubleArgumentType.getDouble(context, "warmth")
                                                                        ))
                                                                )
                                                        )
                                                )

                                                .then(literal("add")
                                                        .requires(source -> source.hasPermissionLevel(2))
                                                        .then(argument("amount", DoubleArgumentType.doubleArg(-100, 100))
                                                                .executes(context -> addWarmth(
                                                                        context.getSource(),
                                                                        List.of(context.getSource().getPlayerOrThrow()),
                                                                        DoubleArgumentType.getDouble(context, "amount")
                                                                ))
                                                                .then(argument("players", EntityArgumentType.players())
                                                                        .executes(context -> addWarmth(
                                                                                context.getSource(),
                                                                                EntityArgumentType.getPlayers(context, "players"),
                                                                                DoubleArgumentType.getDouble(context, "amount")
                                                                        ))
                                                                )
                                                        )
                                                )

                                                .then(literal("reset")
                                                        .requires(source -> source.hasPermissionLevel(2))
                                                        .executes(context -> resetWarmth(
                                                                context.getSource(),
                                                                List.of(context.getSource().getPlayerOrThrow())
                                                        ))
                                                        .then(argument("players", EntityArgumentType.players())
                                                                .executes(context -> resetWarmth(
                                                                        context.getSource(),
                                                                        EntityArgumentType.getPlayers(context, "players")
                                                                ))
                                                        )
                                                )
                                        )

                                        .then(literal("reload")
                                                .requires(source -> source.hasPermissionLevel(2))
                                                .executes(context -> reload(
                                                        context.getSource()
                                                ))
                                        )
                        )
        );
    }

    private static int getWarmth(
            ServerCommandSource source,
            Collection<ServerPlayerEntity> players
    ) {
        for (ServerPlayerEntity player : players) {
            double warmth = TemperatureManager.getWarmth(player);

            source.sendFeedback(
                    () -> Text.literal(
                            player.getName().getString()
                                    + "'s warmth: "
                                    + formatWarmth(warmth)
                    ),
                    false
            );
        }

        return players.size();
    }

    private static int setWarmth(
            ServerCommandSource source,
            Collection<ServerPlayerEntity> players,
            double warmth
    ) {
        for (ServerPlayerEntity player : players) {
            TemperatureManager.setWarmth(player, warmth);

            sendWarmthFeedback(source, player);
        }

        return players.size();
    }

    private static int addWarmth(
            ServerCommandSource source,
            Collection<ServerPlayerEntity> players,
            double amount
    ) {
        for (ServerPlayerEntity player : players) {
            TemperatureManager.addWarmth(player, amount);

            sendWarmthFeedback(source, player);
        }

        return players.size();
    }

    private static int resetWarmth(
            ServerCommandSource source,
            Collection<ServerPlayerEntity> players
    ) {
        for (ServerPlayerEntity player : players) {
            TemperatureManager.resetWarmth(player);

            sendWarmthFeedback(source, player);
        }

        return players.size();
    }

    private static void sendWarmthFeedback(
            ServerCommandSource source,
            ServerPlayerEntity player
    ) {
        double warmth = TemperatureManager.getWarmth(player);

        source.sendFeedback(
                () -> Text.literal(
                        "Set "
                                + player.getName().getString()
                                + "'s warmth to "
                                + formatWarmth(warmth)
                ),
                true
        );
    }

    private static int reload(ServerCommandSource source) {
        if (ConfigManager.reload()) {
            source.sendFeedback(
                    () -> Text.literal(
                            "Frigidus server configuration reloaded successfully."
                    ),
                    true
            );

            return 1;
        }

        source.sendError(
                Text.literal(
                        "Failed to reload Frigidus configuration. "
                                + "Previous configuration retained. Check the server log."
                )
        );

        return 0;
    }

    private static String formatWarmth(double warmth) {
        return String.format(
                Locale.ROOT,
                "%.2f%%",
                warmth
        );
    }
}