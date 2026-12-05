package dev.frigidus.network;

import com.google.gson.Gson;
import dev.frigidus.config.ConfigValidator;
import dev.frigidus.config.EnvironmentConfig;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;

public final class FoodWarmthSyncPacket {

    private static final Gson GSON = new Gson();
    public static final int MAX_JSON_LENGTH = 32767;

    private FoodWarmthSyncPacket() {
    }

    public static PacketByteBuf encode(EnvironmentConfig config) {

        var wire = new com.google.gson.JsonObject();
        wire.add("consumables", GSON.toJsonTree(config.consumables));
        wire.addProperty("configVersion", 2);
        String json = GSON.toJson(wire);
        if (json.length() > MAX_JSON_LENGTH) {
            throw new IllegalArgumentException("Food warmth configuration is too large to synchronize");
        }

        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeVarInt(FrigidusNetworking.PROTOCOL_VERSION);
        buffer.writeString(json, MAX_JSON_LENGTH);
        return buffer;
    }

    public static EnvironmentConfig decode(PacketByteBuf buffer) {
        int version = buffer.readVarInt();
        if (version != FrigidusNetworking.PROTOCOL_VERSION) {
            throw new IllegalArgumentException("Unsupported Frigidus network protocol version");
        }

        String json = buffer.readString(MAX_JSON_LENGTH);
        if (buffer.isReadable()) {
            throw new IllegalArgumentException("Unexpected food warmth packet data");
        }

        EnvironmentConfig config = GSON.fromJson(json, EnvironmentConfig.class);
        ConfigValidator.validate(config);

        return config;
    }
}
