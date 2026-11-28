
package dev.frigidus.temperature.block;

import dev.frigidus.config.BlockConfig;
import dev.frigidus.config.ConfigManager;
import net.minecraft.block.BlockState;

public final class BlockHeatCalculator {

    private BlockHeatCalculator() {
    }

    public static double calculate(
            BlockState state,
            double falloff
    ) {
        BlockConfig.HeatingConfig config =
                ConfigManager.blocks().heating;

        if (!config.enabled) {
            return 0.0;
        }

        BlockConfig.HeatRule rule =
                BlockRuleResolver.resolveHeat(state);

        int luminance = state.getLuminance();

        double multiplier = rule == null
                ? config.defaultMultiplier
                : rule.multiplier;

        double flatHeat = rule == null
                ? 0.0
                : rule.flatHeat;

        double lightHeat = 0.0;

        if (luminance >= config.minimumLightLevel) {
            lightHeat = luminance
                    * config.heatPerLightLevel
                    * multiplier;
        }

        return (lightHeat + flatHeat) * falloff;
    }
}
