package dev.frigidus.command;

import dev.frigidus.Frigidus;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.insulation.EquipmentProviderRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static net.minecraft.server.command.CommandManager.literal;

public final class ServerUtilityCommands {

    private ServerUtilityCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) ->
                        dispatcher.register(
                                literal("frigidus")
                                        .executes(context ->
                                                help(context.getSource())
                                        )

                                        .then(literal("help")
                                                .executes(context ->
                                                        help(context.getSource())
                                                )
                                        )

                                        .then(literal("status")
                                                .requires(source ->
                                                        source.hasPermissionLevel(2)
                                                )
                                                .executes(context ->
                                                        status(context.getSource())
                                                )
                                                .then(literal("clients").executes(context -> clients(context.getSource())))
                                        )
                        )
        );
    }

    private static int help(ServerCommandSource source) {

        header(source, "Frigidus Player Commands");

        command(
                source,
                "/frigidus help",
                "Display available commands"
        );

        command(
                source,
                "/frigidus temperature get",
                "View your current warmth"
        );

        command(
                source,
                "/frigidus client debug",
                "View local temperature diagnostics"
        );

        if (source.hasPermissionLevel(2)) {
            header(source, "Administration");
            command(source, "/frigidus status clients", "View client compatibility");

            command(
                    source,
                    "/frigidus status",
                    "View server system information"
            );

            command(
                    source,
                    "/frigidus reload",
                    "Reload server configuration"
            );

            command(
                    source,
                    "/frigidus debug [player]",
                    "View detailed temperature diagnostics"
            );

            header(source, "Temperature Management");

            command(
                    source,
                    "/frigidus temperature get [players]",
                    "View player warmth"
            );

            command(
                    source,
                    "/frigidus temperature set <warmth> [players]",
                    "Set player warmth"
            );

            command(
                    source,
                    "/frigidus temperature add <amount> [players]",
                    "Adjust player warmth"
            );

            command(
                    source,
                    "/frigidus temperature reset [players]",
                    "Restore initial warmth"
            );

            header(source, "Configuration Management");

            command(
                    source,
                    "/frigidus config validate",
                    "Validate configuration files"
            );

            command(
                    source,
                    "/frigidus config path",
                    "Display configuration directory"
            );

            command(
                    source,
                    "/frigidus config reset",
                    "Display configuration reset options"
            );
        }

        return 1;
    }

    private static int clients(ServerCommandSource source) {
        header(source, "Frigidus Connected Clients");
        state(source, "Client required", ConfigManager.general().requireClientMod);
        for (var player : source.getServer().getPlayerManager().getPlayerList()) {
            field(source, player.getName().getString(), dev.frigidus.network.ServerClientHandshake.describe(player));
        }
        return 1;
    }

    private static int status(ServerCommandSource source) {

        String version = FabricLoader.getInstance()
                .getModContainer(Frigidus.MOD_ID)
                .map(container ->
                        container.getMetadata()
                                .getVersion()
                                .getFriendlyString()
                )
                .orElse("unknown");

        ConfigManager.ConfigSnapshot config =
                ConfigManager.get();

        header(source, "Frigidus Server Status");

        field(source, "Mod version", version);
        state(source, "Temperature system", config.general().enabled);

        field(
                source,
                "Server type",
                source.getServer().isDedicated()
                        ? "Dedicated"
                        : "Integrated"
        );

        field(
                source,
                "Online players",
                source.getServer()
                        .getPlayerManager()
                        .getCurrentPlayerCount()
        );

        header(source, "Temperature Engine");

        field(
                source,
                "Update interval",
                config.general().updateIntervalTicks + " ticks"
        );

        field(
                source,
                "Block search radius",
                config.general().blockSearchRadius + " blocks"
        );

        field(
                source,
                "Warming rate",
                config.general().warmingRatePerSecond + "/s"
        );

        field(
                source,
                "Cooling rate",
                config.general().coolingRatePerSecond + "/s"
        );

        field(
                source,
                "Initial warmth",
                config.general().initialWarmth + "%"
        );

        field(
                source,
                "Death warmth",
                config.general().deathWarmth + "%"
        );

        header(source, "Environment");

        state(
                source,
                "Biome temperature",
                config.environment().biome.enabled
        );

        state(
                source,
                "Weather temperature",
                config.environment().weather.enabled
        );

        state(
                source,
                "Time temperature",
                config.environment().time.enabled
        );

        state(
                source,
                "Water temperature",
                config.environment().water.enabled
        );

        state(
                source,
                "Block heating",
                config.blocks().heating.enabled
        );

        state(
                source,
                "Held-item heating",
                config.blocks().heating.enabled
                        && config.blocks().heating.heldItemHeating.enabled
        );

        field(
                source,
                "Held block heating multiplier",
                config.blocks().heating.heldItemHeating.placedBlockMultiplier
                        + "x"
        );

        field(
                source,
                "Configured warm items",
                config.blocks().heating.heldItemHeating.items.size()
        );

        state(
                source,
                "Block cooling",
                config.blocks().cooling.enabled
        );

        header(source, "Insulation");

        state(
                source,
                "Equipment insulation",
                config.insulation().enabled
        );

        state(
                source,
                "Ground insulation",
                config.insulation().enabled
                        && config.insulation().groundInsulation.enabled
        );

        field(
                source,
                "Configured ground selectors",
                config.insulation().groundInsulation.blocks.size()
        );

        field(
                source,
                "Insulation multiplier",
                config.insulation().insulationMultiplier
        );

        field(
                source,
                "Maximum insulation",
                config.insulation().maximumInsulation + "%"
        );

        field(
                source,
                "Configured item overrides",
                config.insulation().items.size()
        );

        field(
                source,
                "Configured NBT rules",
                config.insulation().nbtRules.size()
        );

        header(source, "Compatibility");

        state(
                source,
                "External equipment providers",
                config.insulation().enableExternalEquipmentProviders
        );

        state(
                source,
                "Trinkets installed",
                FabricLoader.getInstance().isModLoaded("trinkets")
        );

        var providers =
                EquipmentProviderRegistry.getRegisteredProviderIds();

        field(
                source,
                "Registered external providers",
                providers.isEmpty()
                        ? "none"
                        : String.join(", ", providers)
        );

        header(source, "Punishments");

        state(
                source,
                "Cold punishments",
                config.punishments().enabled
        );

        field(
                source,
                "Configured stages",
                config.punishments().stages.size()
        );

        field(
                source,
                "Enabled stages",
                config.punishments().stages.stream()
                        .filter(stage -> stage.enabled)
                        .count()
        );

        header(source, "Player Exemptions");

        state(
                source,
                "Ignore creative players",
                config.general().ignoreCreativePlayers
        );

        state(
                source,
                "Ignore spectators",
                config.general().ignoreSpectators
        );

        field(
                source,
                "Disabled dimensions",
                config.general().disabledDimensions.isEmpty()
                        ? "none"
                        : String.join(
                        ", ",
                        config.general().disabledDimensions
                )
        );

        header(source, "Configuration");

        field(
                source,
                "Configuration version",
                config.general().configVersion
        );

        field(
                source,
                "Configuration directory",
                ConfigManager.getConfigDirectory()
                        .toAbsolutePath()
                        .normalize()
        );

        return 1;
    }

    private static void header(
            ServerCommandSource source,
            String title
    ) {
        source.sendFeedback(
                () -> Text.literal("=== " + title + " ===")
                        .formatted(Formatting.AQUA, Formatting.BOLD),
                false
        );
    }

    private static void field(
            ServerCommandSource source,
            String label,
            Object value
    ) {
        source.sendFeedback(
                () -> Text.literal(label + ": ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(String.valueOf(value))
                                        .formatted(Formatting.WHITE)
                        ),
                false
        );
    }

    private static void state(
            ServerCommandSource source,
            String label,
            boolean enabled
    ) {
        source.sendFeedback(
                () -> Text.literal(label + ": ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(
                                        enabled ? "Enabled" : "Disabled"
                                ).formatted(
                                        enabled
                                                ? Formatting.GREEN
                                                : Formatting.RED
                                )
                        ),
                false
        );
    }

    private static void command(
            ServerCommandSource source,
            String command,
            String description
    ) {
        source.sendFeedback(
                () -> Text.literal(command)
                        .formatted(Formatting.AQUA)
                        .append(
                                Text.literal(" - " + description)
                                        .formatted(Formatting.GRAY)
                        ),
                false
        );
    }
}