package dev.frigidus.command;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureData;
import dev.frigidus.temperature.TemperatureManager;
import dev.frigidus.temperature.block.HeldItemHeatCalculator;
import dev.frigidus.temperature.engine.TemperatureCalculation;
import dev.frigidus.temperature.engine.TemperatureTicker;
import dev.frigidus.temperature.environment.WeatherTemperature;
import dev.frigidus.temperature.insulation.GroundInsulationCalculator;
import dev.frigidus.temperature.insulation.InsulationCalculator;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import java.util.Locale;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class TemperatureDebugCommand {

    private TemperatureDebugCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) ->
                        dispatcher.register(
                                literal("frigidus")
                                        .then(literal("debug")
                                                .requires(source ->
                                                        source.hasPermissionLevel(2)
                                                )
                                                .executes(context ->
                                                        debug(
                                                                context.getSource(),
                                                                context.getSource().getPlayerOrThrow()
                                                        )
                                                )
                                                .then(argument(
                                                        "player",
                                                        EntityArgumentType.player()
                                                ).executes(context ->
                                                        debug(
                                                                context.getSource(),
                                                                EntityArgumentType.getPlayer(
                                                                        context,
                                                                        "player"
                                                                )
                                                        )
                                                ))
                                        )
                        )
        );
    }

    private static int debug(
            ServerCommandSource source,
            ServerPlayerEntity player
    ) {
        TemperatureData data =
                TemperatureManager.getData(player);

        TemperatureCalculation calculation =
                TemperatureTicker.calculateTemperature(player);

        double heldHeating = Math.min(
                calculation.blockHeating(),
                HeldItemHeatCalculator.calculate(player)
        );

        double placedHeating = Math.max(
                0.0,
                calculation.blockHeating() - heldHeating
        );

        double equipmentInsulation =
                InsulationCalculator.calculateEquipment(player);

        double groundInsulation =
                GroundInsulationCalculator.calculate(player);

        double rawInsulation =
                equipmentInsulation + groundInsulation;

        World world = player.getWorld();
        BlockPos pos = player.getBlockPos();

        RegistryEntry<Biome> biome = world.getBiome(pos);

        String biomeId = biome.getKey()
                .map(key -> key.getValue().toString())
                .orElse("unknown");

        String dimension = world.getRegistryKey()
                .getValue()
                .toString();

        Biome.Precipitation precipitation =
                biome.value().getPrecipitation(pos);

        sendHeader(
                source,
                "Frigidus Debug - " + player.getName().getString()
        );

        sendHeader(source, "Player");

        sendValue(
                source,
                "Current warmth",
                format(data.getWarmth()) + "%"
        );

        sendValue(
                source,
                "Previous warmth",
                format(data.getPreviousWarmth()) + "%"
        );

        sendValue(
                source,
                "Last applied target",
                format(data.getTargetWarmth()) + "%"
        );

        sendValue(
                source,
                "Warmth change",
                formatSigned(data.getWarmthChange())
        );

        sendValue(
                source,
                "System active",
                TemperatureManager.isActive(player)
        );

        sendValue(
                source,
                "Game mode exempt",
                TemperatureManager.isExempt(player)
        );

        sendValue(
                source,
                "Dimension disabled",
                TemperatureManager.isDimensionDisabled(player)
        );

        sendHeader(source, "Environment");

        sendValue(source, "Dimension", dimension);
        sendValue(source, "Biome", biomeId);

        sendValue(
                source,
                "Position",
                pos.getX() + ", "
                        + pos.getY() + ", "
                        + pos.getZ()
        );

        sendValue(
                source,
                "Native biome temperature",
                format(biome.value().getTemperature())
        );

        sendValue(
                source,
                "Time of day",
                Math.floorMod(world.getTimeOfDay(), 24000L)
        );

        sendValue(source, "Raining", world.isRaining());
        sendValue(source, "Thundering", world.isThundering());

        sendValue(
                source,
                "Biome precipitation type",
                precipitation.name()
        );

        sendValue(
                source,
                "Sky exposed",
                WeatherTemperature.isExposed(player)
        );

        sendValue(
                source,
                "Touching water",
                player.isTouchingWater()
        );

        sendValue(
                source,
                "Submerged",
                player.isSubmergedInWater()
        );

        sendValue(
                source,
                "Remaining wetness",
                format(data.getWetnessTicks() / 20.0) + "s"
        );

        sendHeader(source, "Temperature Calculation");

        sendValue(
                source,
                "Base biome warmth",
                format(calculation.biomeWarmth())
        );

        sendModifier(
                source,
                "Weather",
                calculation.weatherModifier()
        );

        sendModifier(
                source,
                "Time",
                calculation.timeModifier()
        );

        sendModifier(
                source,
                "Water",
                calculation.waterModifier()
        );

        sendModifier(
                source,
                "Wetness",
                calculation.wetnessModifier()
        );

        sendHeader(source, "Block Temperature");

        sendModifier(
                source,
                "Placed block heating",
                placedHeating
        );

        sendModifier(
                source,
                "Held-item heating",
                heldHeating
        );

        sendModifier(
                source,
                "Combined heating",
                calculation.blockHeating()
        );

        sendModifier(
                source,
                "Nearby block cooling",
                -calculation.nearbyBlockCooling()
        );

        sendModifier(
                source,
                "Contact block cooling",
                -calculation.contactBlockCooling()
        );

        sendValue(
                source,
                "Raw environmental warmth",
                format(calculation.getEnvironmentalWarmth())
        );

        sendValue(
                source,
                "Uninsulated warmth",
                format(calculation.getUninsulatedWarmth()) + "%"
        );

        sendHeader(source, "Insulation");

        sendValue(
                source,
                "Equipment insulation",
                format(equipmentInsulation)
        );

        sendValue(
                source,
                "Ground insulation",
                format(groundInsulation)
        );

        sendValue(
                source,
                "Combined raw insulation",
                format(rawInsulation)
        );

        sendValue(
                source,
                "Insulation multiplier",
                format(ConfigManager.insulation().insulationMultiplier)
                        + "x"
        );

        sendValue(
                source,
                "Effective insulation",
                format(calculation.insulation()) + "%"
        );

        sendModifier(
                source,
                "Insulation bonus",
                calculation.getInsulationBonus()
        );

        sendHeader(source, "Result");

        sendValue(
                source,
                "Calculated environmental target",
                format(calculation.getTargetWarmth()) + "%"
        );

        if (!TemperatureManager.isActive(player)) {
            sendValue(
                    source,
                    "Temperature updates",
                    "Inactive"
            );
        }

        sendValue(
                source,
                "Warming rate",
                format(ConfigManager.general().warmingRatePerSecond)
                        + "/s"
        );

        sendValue(
                source,
                "Cooling rate",
                format(ConfigManager.general().coolingRatePerSecond)
                        + "/s"
        );

        sendValue(
                source,
                "Update interval",
                ConfigManager.general().updateIntervalTicks
                        + " ticks"
        );

        PunishmentDebugInfo.append(
                player,
                message -> source.sendFeedback(
                        () -> message,
                        false
                )
        );

        return 1;
    }

    private static void sendHeader(
            ServerCommandSource source,
            String title
    ) {
        source.sendFeedback(
                () -> Text.literal("=== " + title + " ===")
                        .formatted(Formatting.AQUA, Formatting.BOLD),
                false
        );
    }

    private static void sendValue(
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

    private static void sendModifier(
            ServerCommandSource source,
            String label,
            double value
    ) {
        Formatting color = value > 0.0
                ? Formatting.GREEN
                : value < 0.0
                ? Formatting.RED
                : Formatting.WHITE;

        source.sendFeedback(
                () -> Text.literal(label + ": ")
                        .formatted(Formatting.GRAY)
                        .append(
                                Text.literal(formatSigned(value))
                                        .formatted(color)
                        ),
                false
        );
    }

    private static String format(double value) {
        return String.format(
                Locale.ROOT,
                "%.2f",
                value
        );
    }

    private static String formatSigned(double value) {
        return String.format(
                Locale.ROOT,
                "%+.2f",
                value == 0.0 ? 0.0 : value
        );
    }
}