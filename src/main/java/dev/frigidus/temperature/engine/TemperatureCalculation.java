
package dev.frigidus.temperature.engine;

public record TemperatureCalculation(
        double biomeWarmth,
        double weatherModifier,
        double timeModifier,
        double waterModifier,
        double wetnessModifier,
        double blockHeating,
        double nearbyBlockCooling,
        double contactBlockCooling,
        double insulation
) {

    public double getEnvironmentalWarmth() {
        return biomeWarmth
                + weatherModifier
                + timeModifier
                + waterModifier
                + wetnessModifier
                + blockHeating
                - nearbyBlockCooling
                - contactBlockCooling;
    }

    public double getUninsulatedWarmth() {
        return clamp(getEnvironmentalWarmth());
    }

    public double getWarmthDeficit() {
        return 100.0 - getUninsulatedWarmth();
    }

    public double getInsulationBonus() {
        return getWarmthDeficit()
                * (clamp(insulation) / 100.0);
    }

    public double getTargetWarmth() {
        return clamp(
                getUninsulatedWarmth()
                        + getInsulationBonus()
        );
    }

    private static double clamp(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "Temperature calculation must be finite"
            );
        }

        return Math.max(0.0, Math.min(100.0, value));
    }
}
