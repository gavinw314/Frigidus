package dev.frigidus.client.command;

import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.hud.HudAnimation;
import dev.frigidus.client.hud.HudVisibility;
import dev.frigidus.client.temperature.ClientTemperatureData;
import dev.frigidus.network.FrigidusNetworking;
import dev.frigidus.network.TemperatureSyncPacket;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

public final class ClientDebugCommand {

    private ClientDebugCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> dispatcher.register(
                        ClientCommandManager.literal("frigidus")
                                .then(
                                        ClientCommandManager.literal("client")
                                                .then(
                                                        ClientCommandManager.literal("debug")
                                                                .executes(context ->
                                                                        execute(context.getSource())
                                                                )
                                                )
                                )
                )
        );
    }

    private static int execute(FabricClientCommandSource source) {

        header(source, "=== Frigidus Client Sync Debug ===");

        field(
                source,
                "Local protocol version",
                FrigidusNetworking.PROTOCOL_VERSION
        );

        field(
                source,
                "Packet channel",
                FrigidusNetworking.TEMPERATURE_SYNC
        );

        field(
                source,
                "Synchronized",
                ClientTemperatureData.isSynchronized()
        );

        field(
                source,
                "Received packets",
                ClientTemperatureData.getReceivedPackets()
        );

        field(
                source,
                "Last packet received",
                String.format(
                        Locale.ROOT,
                        "%.2fs ago",
                        ClientTemperatureData.getSecondsSinceLastPacket()
                )
        );

        field(
                source,
                "System active",
                ClientTemperatureData.isActive()
        );

        if (!ClientTemperatureData.isSynchronized()) {
            source.sendFeedback(
                    Text.literal(
                            "No temperature data received from the server."
                    ).formatted(Formatting.YELLOW)
            );

            return 1;
        }

        header(source, "=== Temperature ===");

        field(
                source,
                "Received warmth",
                percentage(ClientTemperatureData.getWarmth())
        );

        field(
                source,
                "Previous warmth",
                percentage(ClientTemperatureData.getPreviousWarmth())
        );

        field(
                source,
                "Displayed warmth",
                percentage(ClientTemperatureData.getDisplayedWarmth())
        );

        field(
                source,
                "Target warmth",
                percentage(ClientTemperatureData.getTargetWarmth())
        );

        field(
                source,
                "Warmth change",
                String.format(
                        Locale.ROOT,
                        "%+.2f",
                        ClientTemperatureData.getWarmthChange()
                )
        );

        field(
                source,
                "Temperature trend",
                getTrendName()
        );

        header(source, "=== HUD Visibility ===");

        field(
                source,
                "Cooling display delay",
                seconds(ClientConfigManager.hud().coolingDisplayDelaySeconds)
        );

        field(
                source,
                "Continuous cooling",
                seconds(HudVisibility.getCoolingSeconds())
        );

        field(
                source,
                "Cooling ticks",
                HudVisibility.getCoolingTicks()
                        + " / "
                        + HudVisibility.getRequiredCoolingTicks()
        );

        field(
                source,
                "Cooling delay satisfied",
                HudVisibility.isCoolingDelaySatisfied()
        );

        field(
                source,
                "HUD can render",
                HudVisibility.canRender(MinecraftClient.getInstance())
        );

        field(
                source,
                "HUD should show",
                HudVisibility.shouldShow(MinecraftClient.getInstance())
        );

        field(
                source,
                "HUD opacity",
                percentage(HudAnimation.getOpacity() * 100.0)
        );

        field(
                source,
                "HUD animating",
                HudAnimation.isAnimating()
        );

        header(source, "=== Interpolation ===");

        field(
                source,
                "Interpolating",
                ClientTemperatureData.isInterpolating()
        );

        field(
                source,
                "Server update interval",
                ClientTemperatureData.getUpdateIntervalTicks() + " ticks"
        );

        field(
                source,
                "Display difference",
                String.format(
                        Locale.ROOT,
                        "%+.4f",
                        ClientTemperatureData.getDisplayedWarmth()
                                - ClientTemperatureData.getWarmth()
                )
        );

        header(source, "=== Punishments ===");

        field(
                source,
                "Active punishment",
                ClientTemperatureData.hasPunishment()
        );

        field(
                source,
                "Punishment stage",
                ClientTemperatureData.hasPunishment()
                        ? ClientTemperatureData.getPunishmentStage()
                        : "none"
        );

        return 1;
    }

    private static String getTrendName() {
        return switch (ClientTemperatureData.getTrend()) {
            case TemperatureSyncPacket.COOLING -> "cooling";
            case TemperatureSyncPacket.WARMING -> "warming";
            default -> "stable";
        };
    }

    private static String percentage(double value) {
        return String.format(Locale.ROOT, "%.2f%%", value);
    }

    private static String seconds(double value) {
        return String.format(Locale.ROOT, "%.2fs", value);
    }

    private static void header(
            FabricClientCommandSource source,
            String value
    ) {
        source.sendFeedback(
                Text.literal(value)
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
}