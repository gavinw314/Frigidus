
package dev.frigidus.temperature.block;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BlockSearchOffsets {

    private static final Map<Integer, List<Offset>> CACHE =
            new HashMap<>();

    private BlockSearchOffsets() {
    }

    public record Offset(
            int x,
            int y,
            int z,
            double distance,
            double falloff
    ) {
    }

    public static synchronized List<Offset> get(
            int radius
    ) {
        if (radius < 1 || radius > 16) {
            throw new IllegalArgumentException(
                    "Search radius must be between 1 and 16"
            );
        }

        return CACHE.computeIfAbsent(
                radius,
                BlockSearchOffsets::generate
        );
    }

    private static List<Offset> generate(
            int radius
    ) {
        List<Offset> offsets = new ArrayList<>();

        int radiusSquared = radius * radius;

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    int distanceSquared =
                            x * x + y * y + z * z;

                    if (distanceSquared > radiusSquared) {
                        continue;
                    }

                    double distance =
                            Math.sqrt(distanceSquared);

                    double falloff =
                            1.0 - distance / (radius + 1.0);

                    offsets.add(
                            new Offset(
                                    x,
                                    y,
                                    z,
                                    distance,
                                    falloff
                            )
                    );
                }
            }
        }

        offsets.sort(
                Comparator.comparingDouble(
                        Offset::distance
                )
        );

        return List.copyOf(offsets);
    }
}
