package dev.frigidus.client.temperature;

import dev.frigidus.network.TemperatureSyncPacket;
import net.minecraft.util.math.MathHelper;

public final class ClientTemperatureData {

    private static final int MAX_INTERPOLATION_TICKS = 10;

    private static boolean synchronizedState = false;

    private static long receivedPackets = 0L;
    private static long lastPacketNanos = 0L;

    private static double warmth = 100.0;
    private static double previousWarmth = 100.0;
    private static double targetWarmth = 100.0;

    private static double displayedWarmth = 100.0;
    private static double previousDisplayedWarmth = 100.0;
    private static double interpolationStartWarmth = 100.0;

    private static int interpolationTicks = 0;
    private static int interpolationDuration = 0;

    private static byte trend = TemperatureSyncPacket.STABLE;

    private static boolean active = false;
    private static String punishmentStage = "";

    private static int updateIntervalTicks = 40;

    private ClientTemperatureData() {
    }

    public static void apply(TemperatureSyncPacket packet) {
        boolean firstPacket = !synchronizedState;
        boolean activeChanged = active != packet.active();
        boolean warmthChanged = Double.compare(
                warmth,
                packet.warmth()
        ) != 0;

        if (firstPacket) {
            previousWarmth = packet.warmth();
        } else if (warmthChanged) {
            previousWarmth = warmth;
        }

        warmth = packet.warmth();
        targetWarmth = packet.targetWarmth();
        trend = packet.trend();
        active = packet.active();
        punishmentStage = packet.punishmentStage();
        updateIntervalTicks = packet.updateIntervalTicks();

        synchronizedState = true;

        receivedPackets++;
        lastPacketNanos = System.nanoTime();

        if (firstPacket || activeChanged || !active) {
            snapDisplayedWarmth();
        } else if (warmthChanged) {
            startInterpolation();
        }
    }

    public static void tick() {
        previousDisplayedWarmth = displayedWarmth;

        if (!isActive()) {
            snapDisplayedWarmth();
            return;
        }

        if (interpolationTicks >= interpolationDuration) {
            displayedWarmth = warmth;
            return;
        }

        interpolationTicks++;

        double progress = MathHelper.clamp(
                (double) interpolationTicks / interpolationDuration,
                0.0,
                1.0
        );

        displayedWarmth = MathHelper.lerp(
                progress,
                interpolationStartWarmth,
                warmth
        );
    }

    private static void startInterpolation() {
        interpolationStartWarmth = displayedWarmth;
        interpolationTicks = 0;

        interpolationDuration = Math.min(
                MAX_INTERPOLATION_TICKS,
                updateIntervalTicks
        );
    }

    private static void snapDisplayedWarmth() {
        displayedWarmth = warmth;
        previousDisplayedWarmth = warmth;
        interpolationStartWarmth = warmth;

        interpolationTicks = 0;
        interpolationDuration = 0;
    }

    public static void reset() {
        synchronizedState = false;

        warmth = 100.0;
        previousWarmth = 100.0;
        targetWarmth = 100.0;

        trend = TemperatureSyncPacket.STABLE;

        active = false;
        punishmentStage = "";

        receivedPackets = 0L;
        lastPacketNanos = 0L;

        updateIntervalTicks = 40;

        snapDisplayedWarmth();
    }

    public static long getReceivedPackets() {
        return receivedPackets;
    }

    public static double getSecondsSinceLastPacket() {
        if (!synchronizedState) {
            return -1.0;
        }

        return (System.nanoTime() - lastPacketNanos)
                / 1_000_000_000.0;
    }

    public static boolean isSynchronized() {
        return synchronizedState;
    }

    public static double getWarmth() {
        return warmth;
    }

    public static double getPreviousWarmth() {
        return previousWarmth;
    }

    public static double getTargetWarmth() {
        return targetWarmth;
    }

    public static double getWarmthChange() {
        return warmth - previousWarmth;
    }

    public static double getDisplayedWarmth() {
        return displayedWarmth;
    }

    public static double getDisplayedWarmth(float tickDelta) {
        return MathHelper.lerp(
                MathHelper.clamp(tickDelta, 0.0F, 1.0F),
                previousDisplayedWarmth,
                displayedWarmth
        );
    }

    public static boolean isInterpolating() {
        return interpolationTicks < interpolationDuration;
    }

    public static byte getTrend() {
        return trend;
    }

    public static boolean isCooling() {
        return isActive()
                && trend == TemperatureSyncPacket.COOLING;
    }

    public static boolean isStable() {
        return isActive()
                && trend == TemperatureSyncPacket.STABLE;
    }

    public static boolean isWarming() {
        return isActive()
                && trend == TemperatureSyncPacket.WARMING;
    }

    public static boolean isActive() {
        return synchronizedState && active;
    }

    public static String getPunishmentStage() {
        return punishmentStage;
    }

    public static boolean hasPunishment() {
        return isActive() && !punishmentStage.isEmpty();
    }

    public static int getUpdateIntervalTicks() {
        return updateIntervalTicks;
    }
}