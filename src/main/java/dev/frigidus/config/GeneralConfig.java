
package dev.frigidus.config;

import java.util.ArrayList;
import java.util.List;

public final class GeneralConfig {

    public int configVersion = 1;

    public boolean enabled = true;

    public int updateIntervalTicks = 40;
    public int blockSearchRadius = 6;

    public double initialWarmth = 100.0;
    public double deathWarmth = 100.0;

    public double warmingRatePerSecond = 1.0;
    public double coolingRatePerSecond = 0.25;

    public boolean ignoreCreativePlayers = true;
    public boolean ignoreSpectators = true;

    public boolean restoreWarmthInDisabledDimensions = true;

    public List<String> disabledDimensions = new ArrayList<>(
            List.of("minecraft:the_nether")
    );
}
