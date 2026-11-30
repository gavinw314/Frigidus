
package dev.frigidus.config;

import java.util.ArrayList;
import java.util.List;

public final class GeneralConfig {

    public int configVersion = 2;

    public boolean enabled = true;
    public boolean requireClientMod = false;
    public boolean requireCompatibleClientVersion = true;
    public boolean logClientHandshakes = false;
    public String missingClientModMessage = "This server requires Frigidus (v0.3.0 or newer). https://github.com/gavinw314/Frigidus/releases";
    public String incompatibleClientMessage = "Your Frigidus client is incompatible with this server. https://github.com/gavinw314/Frigidus/releases";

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
