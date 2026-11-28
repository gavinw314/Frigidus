
package dev.frigidus.temperature;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;



public final class TemperatureData {

    public static final double MIN_WARMTH = 0.0;
    public static final double MAX_WARMTH = 100.0;

    private static final String NBT_WARMTH = "Warmth";

    private double warmth;
    private double previousWarmth;
    private double targetWarmth;

    private int wetnessTicks;

    public TemperatureData(double initialWarmth) {
        reset(initialWarmth);
    }

    public double getWarmth() {
        return warmth;
    }

    public double getPreviousWarmth() {
        return previousWarmth;
    }

    public double getTargetWarmth() {
        return targetWarmth;
    }

    public double getWarmthChange() {
        return warmth - previousWarmth;
    }

    public boolean isCooling() {
        return warmth < previousWarmth;
    }

    public boolean isWarming() {
        return warmth > previousWarmth;
    }

    public void setWarmth(double value) {
        double updated = clampWarmth(value);

        previousWarmth = warmth;
        warmth = updated;
    }

    public void addWarmth(double amount) {
        setWarmth(warmth + amount);
    }

    public void setTargetWarmth(double value) {
        targetWarmth = clampWarmth(value);
    }

    public int getWetnessTicks() {
        return wetnessTicks;
    }

    public void setWetnessTicks(int ticks) {
        wetnessTicks = Math.max(0, ticks);
    }

    public void reduceWetnessTicks(int ticks) {
        if (ticks > 0) {
            wetnessTicks = Math.max(0, wetnessTicks - ticks);
        }
    }

    public void reset(double value) {
        double updated = clampWarmth(value);

        warmth = updated;
        previousWarmth = updated;
        targetWarmth = updated;
        wetnessTicks = 0;
    }


    public NbtCompound writeNbt() {
        NbtCompound nbt = new NbtCompound();

        nbt.putDouble(NBT_WARMTH, warmth);

        return nbt;
    }


    public void readNbt(
            NbtCompound nbt,
            double defaultWarmth
    ) {
        double value = defaultWarmth;

        if (nbt.contains(NBT_WARMTH, NbtElement.NUMBER_TYPE)) {
            double savedWarmth = nbt.getDouble(NBT_WARMTH);

            if (Double.isFinite(savedWarmth)) {
                value = savedWarmth;
            }
        }

        reset(value);
    }

    private static double clampWarmth(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "Warmth must be a finite number"
            );
        }


        return Math.max(
                MIN_WARMTH,
                Math.min(MAX_WARMTH, value)
        );
    }
}
