package dev.frigidus.network;

import dev.frigidus.Frigidus;
import net.minecraft.util.Identifier;

public final class FrigidusNetworking {

    public static final int PROTOCOL_VERSION = 1;

    public static final Identifier TEMPERATURE_SYNC =
            new Identifier(Frigidus.MOD_ID, "temperature_sync");

    private FrigidusNetworking() {
    }
}