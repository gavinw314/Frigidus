package dev.frigidus.client.tooltip;

import dev.frigidus.client.network.ClientInsulationSync;
import dev.frigidus.config.InsulationConfig;
import dev.frigidus.temperature.block.BlockRuleResolver;
import dev.frigidus.temperature.insulation.EquippedItem;
import dev.frigidus.temperature.insulation.NbtInsulationMatcher;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class InsulationTooltip {

    private InsulationTooltip() {
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (!dev.frigidus.client.config.ClientConfigManager.get().insulationTooltips) return;
            InsulationConfig config = ClientInsulationSync.current();
            boolean localEstimate = config == null && !net.minecraft.client.MinecraftClient.getInstance().isInSingleplayer();
            if (config == null) {
                config = dev.frigidus.config.ConfigManager.insulation();
            }
            if (stack.isEmpty() || config == null || !config.enabled) {
                return;
            }

            int before = lines.size();
            addEquipmentInsulation(stack, config, lines);
            addGroundInsulation(stack, config, lines);
            if (localEstimate && lines.size() > before) {
                lines.add(Text.literal("Frigidus: local estimate (not server verified)").formatted(Formatting.GRAY));
            }
        });
    }

    private static void addEquipmentInsulation(
            ItemStack stack,
            InsulationConfig config,
            List<Text> lines
    ) {
        boolean armor = stack.getItem() instanceof ArmorItem;
        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        Double override = config.items.get(itemId);

        if (!armor && (!config.enableExternalEquipmentProviders || override == null)) {
            return;
        }

        String slot = armor
                ? ((ArmorItem) stack.getItem()).getSlotType().getName()
                : "*";
        EquippedItem equipment = new EquippedItem(stack, slot, armor);

        double raw = override != null
                ? override
                : config.defaultArmorInsulation;
        if (stack.hasNbt()) {
            for (InsulationConfig.NbtRule rule : config.nbtRules) {
                if (NbtInsulationMatcher.matches(equipment, rule)) {
                    raw += rule.additionalInsulation;
                }
            }
        }

        append(lines, "tooltip.frigidus.equipment_insulation", raw * config.insulationMultiplier);
    }

    private static void addGroundInsulation(
            ItemStack stack,
            InsulationConfig config,
            List<Text> lines
    ) {
        if (!config.groundInsulation.enabled || !(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }

        Double amount = BlockRuleResolver.resolve(
                blockItem.getBlock().getDefaultState(),
                config.groundInsulation.blocks
        );
        if (amount != null) {
            append(lines, "tooltip.frigidus.ground_insulation", amount * config.insulationMultiplier);
        }
    }

    private static void append(List<Text> lines, String translationKey, double amount) {
        if (!Double.isFinite(amount) || amount <= 0.0) {
            return;
        }

        BigDecimal rounded = BigDecimal.valueOf(amount)
                .setScale(3, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        String displayed = rounded.signum() > 0
                ? rounded.toPlainString()
                : "<0.001";

        if (translationKey.equals("tooltip.frigidus.ground_insulation")) {
            lines.add(Text.empty());
            lines.add(Text.translatable("tooltip.frigidus.ground_header").formatted(Formatting.GRAY));
        }

        lines.add(Text.translatable(translationKey, displayed).formatted(Formatting.BLUE));
    }
}
