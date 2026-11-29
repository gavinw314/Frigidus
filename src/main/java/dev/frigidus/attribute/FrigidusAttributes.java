package dev.frigidus.attribute;

import dev.frigidus.Frigidus;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class FrigidusAttributes {

    public static final EntityAttribute BLOCK_BREAK_SPEED =
            Registry.register(
                    Registries.ATTRIBUTE,
                    new Identifier(
                            Frigidus.MOD_ID,
                            "block_break_speed"
                    ),
                    new ClampedEntityAttribute(
                            "attribute.name.frigidus.block_break_speed",
                            1.0,
                            0.0,
                            1024.0
                    ).setTracked(true)
            );

    private FrigidusAttributes() {
    }

    public static void initialize() {
        Frigidus.LOGGER.info("Frigidus attributes registered");
    }
}