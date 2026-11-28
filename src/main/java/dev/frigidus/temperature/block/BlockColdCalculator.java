
package dev.frigidus.temperature.block;

import dev.frigidus.config.BlockConfig;
import dev.frigidus.config.ConfigManager;
import net.minecraft.block.BlockState;

public final class BlockColdCalculator {

    private BlockColdCalculator() {
    }

    public static double calculateNearby(
            BlockState state,
            double falloff
    ) {
        if (!ConfigManager.blocks().cooling.enabled) {
            return 0.0;
        }

        BlockConfig.ColdRule rule =
                BlockRuleResolver.resolveCold(state);

        if (rule == null) {
            return 0.0;
        }

        return rule.nearby * falloff;
    }

    public static double calculateContact(
            BlockState state
    ) {
        if (!ConfigManager.blocks().cooling.enabled) {
            return 0.0;
        }

        BlockConfig.ColdRule rule =
                BlockRuleResolver.resolveCold(state);

        if (rule == null) {
            return 0.0;
        }

        return rule.contact;
    }
}
