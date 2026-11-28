package dev.frigidus.config;

import net.minecraft.util.Identifier;

import java.util.regex.Pattern;

public final class ConfigSyntaxValidator {

    private static final Pattern BLOCK_WILDCARD =
            Pattern.compile("[a-z0-9_.*-]+:[a-z0-9_./*-]+");

    private static final Pattern NBT_SEGMENT =
            Pattern.compile("[^.\\[\\]]+(?:\\[(?:\\*|[0-9]+)\\])*");

    private static final Pattern EQUIPMENT_SLOT =
            Pattern.compile("[a-z0-9_.-]+(?::[a-z0-9_./-]+)?");

    private ConfigSyntaxValidator() {
    }

    public static void identifier(
            String path,
            String value
    ) {
        ConfigValidator.requireString(path, value);

        ConfigValidator.require(
                value.contains(":")
                        && Identifier.tryParse(value) != null,
                path,
                "must be a valid namespaced identifier: " + value
        );
    }

    public static void blockSelector(
            String path,
            String value
    ) {
        ConfigValidator.requireString(path, value);

        if ("*".equals(value)) {
            return;
        }

        if (value.startsWith("#")) {
            identifier(path, value.substring(1));
            return;
        }

        if (value.contains("*")) {
            ConfigValidator.require(
                    BLOCK_WILDCARD.matcher(value).matches(),
                    path,
                    "invalid block wildcard: " + value
            );

            return;
        }

        identifier(path, value);
    }

    public static void itemSelector(
            String path,
            String value
    ) {
        ConfigValidator.requireString(path, value);

        if ("*".equals(value)) {
            return;
        }

        identifier(path, value);
    }

    public static void equipmentSlot(
            String path,
            String value
    ) {
        ConfigValidator.requireString(path, value);

        if ("*".equals(value)) {
            return;
        }

        ConfigValidator.require(
                EQUIPMENT_SLOT.matcher(value).matches(),
                path,
                "invalid equipment slot: " + value
        );
    }

    public static void nbtPath(
            String path,
            String value
    ) {
        ConfigValidator.requireString(path, value);

        String[] segments = value.split("\\.", -1);

        for (String segment : segments) {
            ConfigValidator.require(
                    NBT_SEGMENT.matcher(segment).matches(),
                    path,
                    "invalid NBT path segment: " + segment
            );

            validateNbtIndices(path, segment);
        }
    }

    private static void validateNbtIndices(
            String path,
            String segment
    ) {
        int start = segment.indexOf('[');

        while (start >= 0) {
            int end = segment.indexOf(']', start);

            String index = segment.substring(start + 1, end);

            if (!"*".equals(index)) {
                try {
                    Integer.parseInt(index);
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException(
                            path + ": NBT list index exceeds integer range"
                    );
                }
            }

            start = segment.indexOf('[', end + 1);
        }
    }

    public static void hudStyle(
            String path,
            String value
    ) {
        ConfigValidator.requireString(path, value);

        ConfigValidator.require(
                "glass_thermometer".equals(value)
                        || "gauge".equals(value),
                path,
                "supported styles are glass_thermometer and gauge"
        );
    }
}