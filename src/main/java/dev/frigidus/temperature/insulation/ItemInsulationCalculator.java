package dev.frigidus.temperature.insulation;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.InsulationConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

public final class ItemInsulationCalculator {

    private ItemInsulationCalculator() {
    }

    public static double calculate(
            EquippedItem equipment
    ) {
        InsulationConfig config =
                ConfigManager.insulation();

        if (!config.enabled || equipment.stack().isEmpty()) {
            return 0.0;
        }

        double baseInsulation =
                calculateBase(equipment);

        double additionalInsulation =
                NbtInsulationMatcher.calculate(equipment);

        return baseInsulation + additionalInsulation;
    }

    public static double calculateBase(
            EquippedItem equipment
    ) {
        InsulationConfig config =
                ConfigManager.insulation();

        ItemStack stack = equipment.stack();

        if (!config.enabled || stack.isEmpty()) {
            return 0.0;
        }

        String itemId = Registries.ITEM
                .getId(stack.getItem())
                .toString();

        Double configuredInsulation =
                config.items.get(itemId);

        if (configuredInsulation != null) {
            return configuredInsulation;
        }

        if (equipment.armor()) {
            return config.defaultArmorInsulation;
        }

        return 0.0;
    }
}
