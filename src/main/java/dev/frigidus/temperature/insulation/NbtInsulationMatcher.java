package dev.frigidus.temperature.insulation;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.InsulationConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.List;

public final class NbtInsulationMatcher {

    private NbtInsulationMatcher() {
    }

    public static double calculate(
            EquippedItem equipment
    ) {
        InsulationConfig config =
                ConfigManager.insulation();

        if (!config.enabled) {
            return 0.0;
        }

        ItemStack stack = equipment.stack();

        if (stack.isEmpty() || !stack.hasNbt()) {
            return 0.0;
        }

        double insulation = 0.0;

        for (InsulationConfig.NbtRule rule :
                config.nbtRules) {

            if (matches(equipment, rule)) {
                insulation += rule.additionalInsulation;
            }
        }

        return insulation;
    }

    public static boolean matches(
            EquippedItem equipment,
            InsulationConfig.NbtRule rule
    ) {
        ItemStack stack = equipment.stack();

        if (stack.isEmpty() || !stack.hasNbt()) {
            return false;
        }

        String itemId = Registries.ITEM
                .getId(stack.getItem())
                .toString();

        if (!rule.item.equals("*")
                && !rule.item.equals(itemId)) {
            return false;
        }

        if (!rule.equipmentSlot.equals("*")
                && !rule.equipmentSlot.equals(equipment.slot())) {
            return false;
        }

        List<String> values =
                NbtPathResolver.resolveStrings(
                        stack.getNbt(),
                        rule.nbtPath
                );

        for (String value : values) {
            if (rule.excludedValues.contains(value)) {
                continue;
            }

            if (rule.allowedValues.isEmpty()
                    || rule.allowedValues.contains(value)) {
                return true;
            }
        }

        return false;
    }
}
