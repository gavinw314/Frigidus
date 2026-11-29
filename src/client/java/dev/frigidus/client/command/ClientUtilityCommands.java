package dev.frigidus.client.command;

import dev.frigidus.Frigidus;
import dev.frigidus.client.config.ClientConfig;
import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.temperature.ClientTemperatureData;
import dev.frigidus.config.ConfigManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class ClientUtilityCommands {

    private ClientUtilityCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) ->
                        dispatcher.register(
                                literal("frigidus")
                                        .then(literal("client")
                                                .executes(context ->
                                                        help(context.getSource())
                                                )

                                                .then(literal("help")
                                                        .executes(context ->
                                                                help(context.getSource())
                                                        )
                                                )

                                                .then(literal("status")
                                                        .executes(context ->
                                                                status(context.getSource())
                                                        )
                                                )
                                        )
                        )
        );
    }

    private static int help(FabricClientCommandSource source) {
        header(source, "Frigidus Client Commands");

        command(
                source,
                "/frigidus client help",
                "Display available client commands"
        );

        command(
                source,
                "/frigidus client status",
                "Display active client settings"
        );

        command(
                source,
                "/frigidus client debug",
                "Display temperature synchronization diagnostics"
        );

        command(
                source,
                "/frigidus client reload",
                "Reload client configuration"
        );

        command(
                source,
                "/frigidus client config validate",
                "Validate client configuration"
        );

        command(
                source,
                "/frigidus client config path",
                "Display client configuration file location"
        );

        command(
                source,
                "/frigidus client config reset",
                "Restore client configuration defaults"
        );

        return 1;
    }

    private static int status(FabricClientCommandSource source) {
        ClientConfig config = ClientConfigManager.get();

        String version = FabricLoader.getInstance()
                .getModContainer(Frigidus.MOD_ID)
                .map(container ->
                        container.getMetadata()
                                .getVersion()
                                .getFriendlyString()
                )
                .orElse("unknown");

        header(source, "Frigidus Client Status");

        header(source, "System");

        field(source, "Mod version", version);

        state(
                source,
                "Temperature synchronized",
                ClientTemperatureData.isSynchronized()
        );

        state(
                source,
                "Temperature system active",
                ClientTemperatureData.isActive()
        );

        header(source, "Temperature HUD");

        state(source, "HUD", config.hud.enabled);

        field(source, "Style", config.hud.style);

        state(source, "Auto-hide", config.hud.autoHide);

        state(
                source,
                "Show when cooling",
                config.hud.showWhenCooling
        );

        field(
                source,
                "Cooling display delay",
                String.format(
                        Locale.ROOT,
                        "%.2fs",
                        config.hud.coolingDisplayDelaySeconds
                )
        );

        field(
                source,
                "Auto-hide threshold",
                percentage(config.hud.hideAboveWarmth)
        );

        field(source, "Scale", config.hud.scale);

        field(source, "Horizontal offset", config.hud.offsetX);
        field(source, "Vertical offset", config.hud.offsetY);

        field(
                source,
                "Fade duration",
                config.hud.fadeTicks + " ticks"
        );

        header(source, "Screen Effects");

        state(
                source,
                "Screen effects",
                config.screenEffects.enabled
        );

        field(
                source,
                "Activation threshold",
                percentage(config.screenEffects.startBelowWarmth)
        );

        field(
                source,
                "Maximum opacity",
                percentage(config.screenEffects.maximumOpacity * 100.0)
        );

        state(source, "Frost", config.screenEffects.frost);
        state(source, "Vignette", config.screenEffects.vignette);
        state(source, "Color tint", config.screenEffects.colorTint);

        header(source, "Configuration");

        field(
                source,
                "Configuration version",
                config.configVersion
        );

        field(
                source,
                "Configuration file",
                ConfigManager.getConfigDirectory()
                        .resolve("client.json")
                        .toAbsolutePath()
                        .normalize()
        );

        return 1;
    }

    private static void header(
            FabricClientCommandSource source,
            String title
    ) {
        source.sendFeedback(
                Text.literal("=== " + title + " ===")
                        .formatted(Formatting.AQUA, Formatting.BOLD)
        );
    }

    private static void field(
            FabricClientCommandSource source,
            String label,
            Object value
    ) {
        source.sendFeedback(
                Text.literal(label + ": ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(String.valueOf(value))
                                        .formatted(Formatting.WHITE)
                        )
        );
    }

    private static void state(
            FabricClientCommandSource source,
            String label,
            boolean enabled
    ) {
        source.sendFeedback(
                Text.literal(label + ": ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(
                                        enabled ? "Enabled" : "Disabled"
                                ).formatted(
                                        enabled
                                                ? Formatting.GREEN
                                                : Formatting.RED
                                )
                        )
        );
    }

    private static void command(
            FabricClientCommandSource source,
            String command,
            String description
    ) {
        source.sendFeedback(
                Text.literal(command)
                        .formatted(Formatting.AQUA)
                        .append(
                                Text.literal(" - " + description)
                                        .formatted(Formatting.GRAY)
                        )
        );
    }

    private static String percentage(double value) {
        return String.format(Locale.ROOT, "%.2f%%", value);
    }
}