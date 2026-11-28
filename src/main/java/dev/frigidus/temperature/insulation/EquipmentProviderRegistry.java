package dev.frigidus.temperature.insulation;

import dev.frigidus.Frigidus;
import dev.frigidus.config.ConfigManager;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class EquipmentProviderRegistry {

    private static final Map<String, EquipmentProvider> PROVIDERS =
            new LinkedHashMap<>();

    private EquipmentProviderRegistry() {
    }

    public static void register(
            EquipmentProvider provider
    ) {
        Objects.requireNonNull(provider);

        String id = provider.getId();

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "Equipment provider ID must not be empty"
            );
        }

        if (PROVIDERS.putIfAbsent(id, provider) != null) {
            throw new IllegalArgumentException(
                    "Equipment provider already registered: " + id
            );
        }

        Frigidus.LOGGER.info(
                "Registered equipment provider: {}",
                id
        );
    }

    public static List<EquippedItem> collect(
            ServerPlayerEntity player
    ) {
        List<EquippedItem> equipment =
                new ArrayList<>();

        Set<ItemStack> seen =
                Collections.newSetFromMap(
                        new IdentityHashMap<>()
                );

        addEquipment(
                equipment,
                seen,
                VanillaEquipmentProvider.collect(player)
        );

        if (!ConfigManager.insulation()
                .enableExternalEquipmentProviders) {
            return List.copyOf(equipment);
        }

        for (EquipmentProvider provider :
                PROVIDERS.values()) {

            addEquipment(
                    equipment,
                    seen,
                    provider.getEquipment(player)
            );
        }

        return List.copyOf(equipment);
    }

    private static void addEquipment(
            List<EquippedItem> equipment,
            Set<ItemStack> seen,
            List<EquippedItem> additional
    ) {
        for (EquippedItem item : additional) {
            if (item == null
                    || item.stack() == null
                    || item.stack().isEmpty()) {
                continue;
            }

            if (seen.add(item.stack())) {
                equipment.add(item);
            }
        }
    }

    public static List<String> getRegisteredProviderIds() {
        return List.copyOf(PROVIDERS.keySet());
    }
}
