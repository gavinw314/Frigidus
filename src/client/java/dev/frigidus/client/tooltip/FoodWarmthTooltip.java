package dev.frigidus.client.tooltip;

import dev.frigidus.client.config.ClientConfigManager;
import dev.frigidus.client.network.ClientFoodWarmthSync;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.ConsumableWarmth;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FoodWarmthTooltip {
    private FoodWarmthTooltip() {
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (stack.isEmpty() || !ClientConfigManager.get().foodWarmthTooltips) return;
            var config = ClientFoodWarmthSync.current();
            if (config == null) config = ConfigManager.environment();
            double warmth = ConsumableWarmth.declaredWarmth(stack, config.consumables, false);
            if (warmth <= 0.0) return;
            double guaranteed = ConsumableWarmth.declaredWarmth(stack, config.consumables, true);
            String amount = BigDecimal.valueOf(warmth).setScale(3, RoundingMode.HALF_UP)
                    .stripTrailingZeros().toPlainString();
            lines.add(Text.translatable(guaranteed < warmth ? "tooltip.frigidus.food_warmth_possible"
                    : "tooltip.frigidus.food_warmth", amount).formatted(Formatting.BLUE));
        });
    }
}
