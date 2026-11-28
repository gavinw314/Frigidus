package dev.frigidus.command;

import dev.frigidus.config.ConfigInspection;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.function.Consumer;

public final class ConfigCommandFeedback {

    private ConfigCommandFeedback() {
    }

    public static int sendValidationResults(
            String title,
            List<ConfigInspection.Result> results,
            Consumer<Text> output
    ) {
        output.accept(
                Text.literal("=== " + title + " ===")
                        .formatted(Formatting.AQUA, Formatting.BOLD)
        );

        int valid = 0;
        int invalid = 0;
        int missing = 0;

        for (ConfigInspection.Result result : results) {
            Formatting color = switch (result.status()) {
                case VALID -> Formatting.GREEN;
                case INVALID -> Formatting.RED;
                case MISSING -> Formatting.YELLOW;
            };

            switch (result.status()) {
                case VALID -> valid++;
                case INVALID -> invalid++;
                case MISSING -> missing++;
            }

            output.accept(
                    Text.literal(result.filename() + ": ")
                            .formatted(Formatting.GRAY)
                            .append(
                                    Text.literal(result.status().name())
                                            .formatted(color)
                            )
            );

            if (!result.isValid()) {
                output.accept(
                        Text.literal("  " + result.message())
                                .formatted(color)
                );
            }
        }

        boolean successful = invalid == 0 && missing == 0;

        output.accept(
                Text.literal(
                        valid + " valid, "
                                + invalid + " invalid, "
                                + missing + " missing."
                ).formatted(
                        successful
                                ? Formatting.GREEN
                                : Formatting.YELLOW
                )
        );

        output.accept(
                Text.literal("No configuration changes applied.")
                        .formatted(Formatting.GRAY)
        );

        return successful ? 1 : 0;
    }
}