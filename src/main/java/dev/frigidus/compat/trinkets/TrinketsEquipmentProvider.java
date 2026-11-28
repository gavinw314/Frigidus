
package dev.frigidus.compat.trinkets;

import dev.emi.trinkets.api.SlotType;
import dev.emi.trinkets.api.TrinketsApi;
import dev.frigidus.temperature.insulation.EquipmentProvider;
import dev.frigidus.temperature.insulation.EquippedItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public final class TrinketsEquipmentProvider
        implements EquipmentProvider {

    @Override
    public String getId() {
        return "trinkets";
    }

    @Override
    public List<EquippedItem> getEquipment(
            ServerPlayerEntity player
    ) {
        List<EquippedItem> equipment =
                new ArrayList<>();

        TrinketsApi.getTrinketComponent(player)
                .ifPresent(component -> {

                    for (var entry :
                            component.getAllEquipped()) {

                        ItemStack stack = entry.getRight();

                        if (stack.isEmpty()) {
                            continue;
                        }

                        SlotType slotType = entry.getLeft()
                                .inventory()
                                .getSlotType();

                        String slot = "trinkets:"
                                + slotType.getGroup()
                                + "/"
                                + slotType.getName();

                        equipment.add(
                                new EquippedItem(
                                        stack,
                                        slot,
                                        false
                                )
                        );
                    }
                });

        return equipment;
    }
}
