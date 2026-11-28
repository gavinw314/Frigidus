package dev.frigidus.temperature.insulation;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;

public interface EquipmentProvider {

    String getId();

    List<EquippedItem> getEquipment(
            ServerPlayerEntity player
    );
}
