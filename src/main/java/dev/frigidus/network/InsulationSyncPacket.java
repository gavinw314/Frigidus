package dev.frigidus.network;

import com.google.gson.Gson;
import dev.frigidus.config.ConfigValidator;
import dev.frigidus.config.InsulationConfig;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;

public final class InsulationSyncPacket {

    private static final Gson GSON = new Gson();
    public static final int MAX_JSON_LENGTH = 32767;

    private InsulationSyncPacket() {
    }

    public static PacketByteBuf encode(InsulationConfig config) {
        dev.frigidus.Frigidus.LOGGER.info(
                "Sending insulation: boots={}, default={}, multiplier={}, rules={}",
                config.items.get("minecraft:leather_boots"),
                config.defaultArmorInsulation,
                config.insulationMultiplier,
                config.nbtRules.size()
        );

        String json = GSON.toJson(config);
        if (json.length() > MAX_JSON_LENGTH) {
            throw new IllegalArgumentException("Insulation configuration is too large to synchronize");
        }

        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeVarInt(FrigidusNetworking.PROTOCOL_VERSION);
        buffer.writeString(json, MAX_JSON_LENGTH);
        return buffer;
    }

    public static InsulationConfig decode(PacketByteBuf buffer) {
        int version = buffer.readVarInt();
        if (version != FrigidusNetworking.PROTOCOL_VERSION) {
            throw new IllegalArgumentException("Unsupported Frigidus network protocol version");
        }

        String json = buffer.readString(MAX_JSON_LENGTH);
        if (buffer.isReadable()) {
            throw new IllegalArgumentException("Unexpected insulation packet data");
        }

        InsulationConfig config = GSON.fromJson(json, InsulationConfig.class);
        ConfigValidator.validate(config);

        dev.frigidus.Frigidus.LOGGER.info(
                "Received insulation: boots={}, default={}, multiplier={}, rules={}",
                config.items.get("minecraft:leather_boots"),
                config.defaultArmorInsulation,
                config.insulationMultiplier,
                config.nbtRules.size()
        );
        return config;
    }
}
