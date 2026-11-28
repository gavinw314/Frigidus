
package dev.frigidus.temperature.block;

import dev.frigidus.config.BlockConfig;
import dev.frigidus.config.ConfigManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public final class BlockRuleResolver {

    private static final Map<Block, Optional<BlockConfig.HeatRule>>
            HEAT_CACHE = new HashMap<>();

    private static final Map<Block, Optional<BlockConfig.ColdRule>>
            COLD_CACHE = new HashMap<>();

    private static final Map<String, Pattern>
            PATTERN_CACHE = new HashMap<>();

    private static BlockConfig cachedConfig;

    private BlockRuleResolver() {
    }

    public static BlockConfig.HeatRule resolveHeat(
            BlockState state
    ) {
        BlockConfig config = getConfig();

        return HEAT_CACHE.computeIfAbsent(
                state.getBlock(),
                block -> Optional.ofNullable(
                        resolve(state, config.heating.overrides)
                )
        ).orElse(null);
    }

    public static BlockConfig.ColdRule resolveCold(
            BlockState state
    ) {
        BlockConfig config = getConfig();

        return COLD_CACHE.computeIfAbsent(
                state.getBlock(),
                block -> Optional.ofNullable(
                        resolve(state, config.cooling.overrides)
                )
        ).orElse(null);
    }

    private static BlockConfig getConfig() {
        BlockConfig config = ConfigManager.blocks();

        if (cachedConfig != config) {
            clearCache();
            cachedConfig = config;
        }

        return config;
    }

    private static <T> T resolve(
            BlockState state,
            Map<String, T> rules
    ) {
        String blockId = Registries.BLOCK
                .getId(state.getBlock())
                .toString();

        T exact = rules.get(blockId);

        if (exact != null) {
            return exact;
        }

        for (Map.Entry<String, T> entry : rules.entrySet()) {
            String selector = entry.getKey();

            if (!selector.startsWith("#")) {
                continue;
            }

            Identifier tagId = Identifier.tryParse(
                    selector.substring(1)
            );

            if (tagId == null) {
                continue;
            }

            TagKey<Block> tag = TagKey.of(
                    RegistryKeys.BLOCK,
                    tagId
            );

            if (state.isIn(tag)) {
                return entry.getValue();
            }
        }

        for (Map.Entry<String, T> entry : rules.entrySet()) {
            String selector = entry.getKey();

            if (selector.startsWith("#")
                    || !selector.contains("*")
                    || selector.equals("*")) {
                continue;
            }

            Pattern pattern = PATTERN_CACHE.computeIfAbsent(
                    selector,
                    BlockRuleResolver::compilePattern
            );

            if (pattern.matcher(blockId).matches()) {
                return entry.getValue();
            }
        }

        return rules.get("*");
    }

    private static Pattern compilePattern(
            String selector
    ) {
        StringBuilder expression = new StringBuilder("^");

        String[] parts = selector.split("\\*", -1);

        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                expression.append(".*");
            }

            expression.append(
                    Pattern.quote(parts[i])
            );
        }

        expression.append("$");

        return Pattern.compile(
                expression.toString()
        );
    }

    public static void clearCache() {
        HEAT_CACHE.clear();
        COLD_CACHE.clear();
        PATTERN_CACHE.clear();
        cachedConfig = null;
    }
}
