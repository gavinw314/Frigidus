package dev.frigidus.network;

import dev.frigidus.Frigidus;
import net.minecraft.util.Identifier;

public final class FrigidusNetworking {

    public static final int PROTOCOL_VERSION = 3;

    public static final Identifier TEMPERATURE_SYNC =
            new Identifier(Frigidus.MOD_ID, "temperature_sync");

    public static final Identifier INSULATION_SYNC =
            new Identifier(Frigidus.MOD_ID, "insulation_sync");

    public static final Identifier FOOD_WARMTH_SYNC = new Identifier(Frigidus.MOD_ID, "food_warmth_sync");

    public static final Identifier LOGIN_HELLO = new Identifier(Frigidus.MOD_ID, "login_hello");
    public static final Identifier CLIENT_HELLO = new Identifier(Frigidus.MOD_ID, "client_hello");
    public static final Identifier COLD_NOTICE = new Identifier(Frigidus.MOD_ID, "cold_notice");

    private FrigidusNetworking() {
    }
}