package dev.frigidus.temperature.insulation;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public final class VanillaEquipmentProvider {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private VanillaEquipmentProvider() {
    }

    public static List<EquippedItem> collect(
            ServerPlayerEntity player
    ) {
        List<EquippedItem> equipment = new ArrayList<>(4);

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getEquippedStack(slot);

            if (stack.isEmpty()) {
                continue;
            }

            equipment.add(
                    new EquippedItem(
                            stack,
                            slot.getName(),
                            stack.getItem() instanceof ArmorItem
                    )
            );
        }

        return equipment;
    }
}
