
package dev.frigidus.compat;

import dev.frigidus.Frigidus;
import dev.frigidus.compat.trinkets.TrinketsEquipmentProvider;
import dev.frigidus.temperature.insulation.EquipmentProviderRegistry;
import net.fabricmc.loader.api.FabricLoader;

public final class CompatibilityManager {

    private CompatibilityManager() {
    }

    public static void initialize() {
        initializeTrinkets();
    }

    private static void initializeTrinkets() {
        if (!FabricLoader.getInstance()
                .isModLoaded("trinkets")) {

            Frigidus.LOGGER.info(
                    "Trinkets not installed; skipping compatibility"
            );

            return;
        }

        EquipmentProviderRegistry.register(
                new TrinketsEquipmentProvider()
        );

        Frigidus.LOGGER.info(
                "Trinkets compatibility initialized"
        );
    }
}
