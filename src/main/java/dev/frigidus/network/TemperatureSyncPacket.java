package dev.frigidus.network;

import net.minecraft.network.PacketByteBuf;

public record TemperatureSyncPacket(
        int protocolVersion,
        double warmth,
        double targetWarmth,
        byte trend,
        boolean active,
        String punishmentStage,
        int updateIntervalTicks
) {

    public static final byte COOLING = -1;
    public static final byte STABLE = 0;
    public static final byte WARMING = 1;

    public static final int MAX_STAGE_ID_LENGTH = 256;

    public TemperatureSyncPacket {
        if (protocolVersion != FrigidusNetworking.PROTOCOL_VERSION) {
            throw new IllegalArgumentException("Unsupported Frigidus protocol version");
        }

        validateWarmth(warmth, "warmth");
        validateWarmth(targetWarmth, "targetWarmth");

        if (trend < COOLING || trend > WARMING) {
            throw new IllegalArgumentException("Invalid temperature trend");
        }

        if (punishmentStage == null
                || punishmentStage.length() > MAX_STAGE_ID_LENGTH) {
            throw new IllegalArgumentException("Invalid punishment stage");
        }

        if (updateIntervalTicks < 1 || updateIntervalTicks > 1200) {
            throw new IllegalArgumentException("Invalid temperature update interval");
        }
    }

    public void encode(PacketByteBuf buffer) {
        buffer.writeVarInt(protocolVersion);
        buffer.writeDouble(warmth);
        buffer.writeDouble(targetWarmth);
        buffer.writeByte(trend);
        buffer.writeBoolean(active);
        buffer.writeString(punishmentStage, MAX_STAGE_ID_LENGTH);
        buffer.writeVarInt(updateIntervalTicks);
    }

    public static TemperatureSyncPacket decode(PacketByteBuf buffer) {
        int protocolVersion = buffer.readVarInt();

        if (protocolVersion != FrigidusNetworking.PROTOCOL_VERSION) {
            throw new IllegalArgumentException("Unsupported Frigidus protocol version");
        }

        TemperatureSyncPacket packet = new TemperatureSyncPacket(
                protocolVersion,
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readByte(),
                buffer.readBoolean(),
                buffer.readString(MAX_STAGE_ID_LENGTH),
                buffer.readVarInt()
        );

        if (buffer.isReadable()) {
            throw new IllegalArgumentException("Unexpected temperature packet data");
        }

        return packet;
    }

    public boolean isCooling() {
        return trend == COOLING;
    }

    public boolean isStable() {
        return trend == STABLE;
    }

    public boolean isWarming() {
        return trend == WARMING;
    }

    public boolean hasPunishment() {
        return !punishmentStage.isEmpty();
    }

    private static void validateWarmth(double value, String field) {
        if (!Double.isFinite(value) || value < 0.0 || value > 100.0) {
            throw new IllegalArgumentException("Invalid temperature field: " + field);
        }
    }
}