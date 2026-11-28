package dev.frigidus.temperature.insulation;

import net.minecraft.item.ItemStack;

public record EquippedItem(
        ItemStack stack,
        String slot,
        boolean armor
) {
}
