package dev.frigidus.config;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ConfigValidator {

    private ConfigValidator() {
    }

    public static void validate(GeneralConfig config) {
        requireObject("general", config);
        validateVersion("general", config.configVersion);
        requireString("general.missingClientModMessage", config.missingClientModMessage);
        requireString("general.incompatibleClientMessage", config.incompatibleClientMessage);

        range("general.updateIntervalTicks",
                config.updateIntervalTicks, 1, 1200);

        range("general.blockSearchRadius",
                config.blockSearchRadius, 1, 16);

        range("general.initialWarmth",
                config.initialWarmth, 0, 100);

        range("general.deathWarmth",
                config.deathWarmth, 0, 100);

        range("general.warmingRatePerSecond",
                config.warmingRatePerSecond, 0, 100);

        range("general.coolingRatePerSecond",
                config.coolingRatePerSecond, 0, 100);

        requireObject(
                "general.disabledDimensions",
                config.disabledDimensions
        );

        for (int i = 0; i < config.disabledDimensions.size(); i++) {
            ConfigSyntaxValidator.identifier(
                    "general.disabledDimensions[" + i + "]",
                    config.disabledDimensions.get(i)
            );
        }
    }

    public static void validate(EnvironmentConfig config) {
        requireObject("environment", config);
        validateVersion("environment", config.configVersion);
        requireObject("environment.consumables", config.consumables);
        requireObject("environment.consumables.items", config.consumables.items);
        config.consumables.items.forEach((id, amount) -> {
            ConfigSyntaxValidator.identifier("environment.consumables.items", id);
            requireObject(id, amount);
            range(id, amount, 0, 100);
        });
        requireObject("environment.consumables.effects", config.consumables.effects);
        config.consumables.effects.forEach((id, amount) -> {
            ConfigSyntaxValidator.identifier("environment.consumables.effects", id);
            requireObject(id, amount);
            range("environment.consumables.effects." + id, amount, 0, 100);
        });
        requireObject("environment.sleeping", config.sleeping);
        range("environment.sleeping.warmthRestoration", config.sleeping.warmthRestoration, 0, 100);

        requireObject("environment.biome", config.biome);
        requireObject("environment.weather", config.weather);
        requireObject("environment.time", config.time);
        requireObject("environment.water", config.water);

        nonNegative("environment.biome.temperatureMultiplier",
                config.biome.temperatureMultiplier);

        finite("environment.biome.temperatureOffset",
                config.biome.temperatureOffset);

        requireObject("environment.biome.overrides",
                config.biome.overrides);

        config.biome.overrides.forEach((key, value) -> {
            String path = "environment.biome.overrides." + key;

            ConfigSyntaxValidator.identifier(path + ".key", key);

            requireObject(path, value);
            finite(path, value);
        });

        nonNegative("environment.weather.rainCooling",
                config.weather.rainCooling);

        nonNegative("environment.weather.snowfallCooling",
                config.weather.snowfallCooling);

        nonNegative("environment.weather.thunderCooling",
                config.weather.thunderCooling);

        nonNegative("environment.time.nightCooling",
                config.time.nightCooling);

        nonNegative("environment.time.dayWarming",
                config.time.dayWarming);

        nonNegative("environment.water.touchingWaterCooling",
                config.water.touchingWaterCooling);

        nonNegative("environment.water.submergedCooling",
                config.water.submergedCooling);

        nonNegative("environment.water.wetnessDurationSeconds",
                config.water.wetnessDurationSeconds);

        nonNegative("environment.water.maximumWetnessCooling",
                config.water.maximumWetnessCooling);
    }

    public static void validate(BlockConfig config) {
        requireObject("blocks", config);
        validateVersion("blocks", config.configVersion);

        requireObject("blocks.heating", config.heating);
        requireObject("blocks.cooling", config.cooling);

        range("blocks.heating.minimumLightLevel",
                config.heating.minimumLightLevel, 0, 15);

        nonNegative("blocks.heating.heatPerLightLevel",
                config.heating.heatPerLightLevel);

        nonNegative("blocks.heating.defaultMultiplier",
                config.heating.defaultMultiplier);

        nonNegative("blocks.heating.maximumCombinedHeat",
                config.heating.maximumCombinedHeat);

        requireObject(
                "blocks.heating.heldItemHeating",
                config.heating.heldItemHeating
        );

        nonNegative(
                "blocks.heating.heldItemHeating.placedBlockMultiplier",
                config.heating.heldItemHeating.placedBlockMultiplier
        );

        requireObject(
                "blocks.heating.heldItemHeating.items",
                config.heating.heldItemHeating.items
        );

        config.heating.heldItemHeating.items.forEach((key, value) -> {
            String path = "blocks.heating.heldItemHeating.items." + key;

            ConfigSyntaxValidator.identifier(path + ".key", key);

            requireObject(path, value);
            nonNegative(path, value);
        });

        requireObject("blocks.heating.overrides",
                config.heating.overrides);

        config.heating.overrides.forEach((key, rule) -> {
            String path = "blocks.heating.overrides." + key;

            ConfigSyntaxValidator.blockSelector(path + ".key", key);

            requireObject(path, rule);

            nonNegative(path + ".multiplier", rule.multiplier);
            nonNegative(path + ".flatHeat", rule.flatHeat);
        });

        nonNegative("blocks.cooling.maximumNearbyCooling",
                config.cooling.maximumNearbyCooling);

        nonNegative("blocks.cooling.maximumContactCooling",
                config.cooling.maximumContactCooling);

        requireObject("blocks.cooling.overrides",
                config.cooling.overrides);

        config.cooling.overrides.forEach((key, rule) -> {
            String path = "blocks.cooling.overrides." + key;

            ConfigSyntaxValidator.blockSelector(path + ".key", key);

            requireObject(path, rule);

            nonNegative(path + ".contact", rule.contact);
            nonNegative(path + ".nearby", rule.nearby);
        });
    }

    public static void validate(InsulationConfig config) {
        requireObject("insulation", config);
        validateVersion("insulation", config.configVersion);

        range("insulation.insulationMultiplier",
                config.insulationMultiplier, 0, 10);

        range("insulation.defaultArmorInsulation",
                config.defaultArmorInsulation, 0, 100);

        range("insulation.maximumInsulation",
                config.maximumInsulation, 0, 100);

        requireObject(
                "insulation.groundInsulation",
                config.groundInsulation
        );

        requireObject(
                "insulation.groundInsulation.blocks",
                config.groundInsulation.blocks
        );

        config.groundInsulation.blocks.forEach((key, value) -> {
            String path = "insulation.groundInsulation.blocks." + key;

            ConfigSyntaxValidator.blockSelector(path + ".key", key);

            requireObject(path, value);
            range(path, value, 0, 100);
        });

        requireObject("insulation.items", config.items);

        for (Map.Entry<String, Double> entry : config.items.entrySet()) {
            String path = "insulation.items." + entry.getKey();

            ConfigSyntaxValidator.identifier(
                    path + ".key",
                    entry.getKey()
            );

            requireObject(path, entry.getValue());
            range(path, entry.getValue(), 0, 100);
        }

        requireObject("insulation.nbtRules", config.nbtRules);

        for (int i = 0; i < config.nbtRules.size(); i++) {
            InsulationConfig.NbtRule rule = config.nbtRules.get(i);
            String path = "insulation.nbtRules[" + i + "]";

            requireObject(path, rule);

            ConfigSyntaxValidator.itemSelector(
                    path + ".item",
                    rule.item
            );

            ConfigSyntaxValidator.equipmentSlot(
                    path + ".equipmentSlot",
                    rule.equipmentSlot
            );

            ConfigSyntaxValidator.nbtPath(
                    path + ".nbtPath",
                    rule.nbtPath
            );

            validateStrings(
                    path + ".allowedValues",
                    rule.allowedValues
            );

            validateStrings(
                    path + ".excludedValues",
                    rule.excludedValues
            );

            range(path + ".additionalInsulation",
                    rule.additionalInsulation, 0, 100);
        }
    }

    public static void validate(PunishmentConfig config) {
        requireObject("punishments", config);
        validateVersion("punishments", config.configVersion);
        requireObject("punishments.notifications", config.notifications);
        range("punishments.notifications.cooldownTicks", config.notifications.cooldownTicks, 0, 72000);

        range("punishments.recoveryHysteresis",
                config.recoveryHysteresis, 0, 100);

        range("punishments.effectRefreshIntervalTicks",
                config.effectRefreshIntervalTicks, 1, 1200);

        range("punishments.effectDurationTicks",
                config.effectDurationTicks, 1, 12000);

        require(
                config.effectDurationTicks > config.effectRefreshIntervalTicks,
                "punishments.effectDurationTicks",
                "must exceed effectRefreshIntervalTicks"
        );

        requireObject("punishments.stages", config.stages);

        Set<String> stageIds = new HashSet<>();
        Set<Double> thresholds = new HashSet<>();

        for (int i = 0; i < config.stages.size(); i++) {
            PunishmentConfig.Stage stage = config.stages.get(i);
            String path = "punishments.stages[" + i + "]";

            requireObject(path, stage);
            requireString(path + ".id", stage.id);

            require(
                    stage.id.length() <= 256,
                    path + ".id",
                    "must not exceed 256 characters"
            );

            require(
                    stageIds.add(stage.id),
                    path + ".id",
                    "duplicate stage ID"
            );

            range(path + ".threshold", stage.threshold, 0, 100);

            require(
                    thresholds.add(
                            stage.threshold == 0.0
                                    ? 0.0
                                    : stage.threshold
                    ),
                    path + ".threshold",
                    "duplicate stage threshold"
            );

            requireObject(path + ".attributes", stage.attributes);
            requireObject(path + ".effects", stage.effects);
            requireObject(path + ".damage", stage.damage);

            Set<String> attributeIds = new HashSet<>();

            for (int j = 0; j < stage.attributes.size(); j++) {
                PunishmentConfig.AttributeRule rule =
                        stage.attributes.get(j);

                String rulePath = path + ".attributes[" + j + "]";

                requireObject(rulePath, rule);
                requireString(rulePath + ".id", rule.id);

                ConfigSyntaxValidator.identifier(
                        rulePath + ".attribute",
                        rule.attribute
                );

                requireObject(rulePath + ".operation", rule.operation);

                finite(rulePath + ".amount", rule.amount);

                require(
                        attributeIds.add(rule.id),
                        rulePath + ".id",
                        "duplicate attribute rule ID"
                );
            }

            Set<String> effectIds = new HashSet<>();

            for (int j = 0; j < stage.effects.size(); j++) {
                PunishmentConfig.EffectRule rule =
                        stage.effects.get(j);

                String rulePath = path + ".effects[" + j + "]";

                requireObject(rulePath, rule);

                ConfigSyntaxValidator.identifier(
                        rulePath + ".effect",
                        rule.effect
                );

                range(rulePath + ".amplifier",
                        rule.amplifier, 0, 255);

                require(
                        effectIds.add(rule.effect),
                        rulePath + ".effect",
                        "duplicate status effect"
                );
            }

            Set<String> damageIds = new HashSet<>();

            for (int j = 0; j < stage.damage.size(); j++) {
                PunishmentConfig.DamageRule rule =
                        stage.damage.get(j);

                String rulePath = path + ".damage[" + j + "]";

                requireObject(rulePath, rule);
                requireString(rulePath + ".id", rule.id);

                ConfigSyntaxValidator.identifier(
                        rulePath + ".damageType",
                        rule.damageType
                );

                range(rulePath + ".amount",
                        rule.amount, 0, Float.MAX_VALUE);

                range(rulePath + ".intervalTicks",
                        rule.intervalTicks, 1, Integer.MAX_VALUE);

                require(
                        damageIds.add(rule.id),
                        rulePath + ".id",
                        "duplicate damage rule ID"
                );
            }
        }
    }

    public static void validateVersion(String path, int version) {
        require(
                version == 1 || version == 2,
                path + ".configVersion",
                "unsupported configuration version: " + version
        );
    }

    public static void requireObject(String path, Object value) {
        require(value != null, path, "must not be null");
    }

    public static void requireString(String path, String value) {
        require(
                value != null && !value.isBlank(),
                path,
                "must not be empty"
        );
    }

    public static void validateStrings(
            String path,
            List<String> values
    ) {
        requireObject(path, values);

        for (int i = 0; i < values.size(); i++) {
            requireString(path + "[" + i + "]", values.get(i));
        }
    }

    public static void finite(String path, double value) {
        require(
                Double.isFinite(value),
                path,
                "must be a finite number"
        );
    }

    public static void nonNegative(String path, double value) {
        finite(path, value);

        require(
                value >= 0,
                path,
                "must not be negative"
        );
    }

    public static void range(
            String path,
            double value,
            double minimum,
            double maximum
    ) {
        finite(path, value);

        require(
                value >= minimum && value <= maximum,
                path,
                "must be between " + minimum + " and " + maximum
        );
    }

    public static void require(
            boolean condition,
            String path,
            String message
    ) {
        if (!condition) {
            throw new IllegalArgumentException(path + ": " + message);
        }
    }
}