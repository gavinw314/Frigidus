
package dev.frigidus.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class EnvironmentConfig {

    public int configVersion = 2;

    public BiomeConfig biome = new BiomeConfig();
    public WeatherConfig weather = new WeatherConfig();
    public TimeConfig time = new TimeConfig();
    public WaterConfig water = new WaterConfig();

    public ConsumablesConfig consumables = new ConsumablesConfig();
    public SleepingConfig sleeping = new SleepingConfig();

    public static final class ConsumablesConfig {
        public boolean enabled = true;
        public Map<String, Double> items = new LinkedHashMap<>(Map.of(
                "minecraft:mushroom_stew", 100.0,
                "minecraft:rabbit_stew", 100.0,
                "minecraft:beetroot_soup", 100.0));
        public boolean effectsEnabled = true;
        public Map<String, Double> effects = new LinkedHashMap<>(Map.of(
                "brewinandchewin:satisfaction", 100.0,
                "farmersdelight:nourishment", 100.0,
                "farmersdelight:comfort", 100.0,
                "festive_delight:hot_heart", 100.0));
    }

    public static final class SleepingConfig {
        public boolean enabled = false;
        public double warmthRestoration = 25.0;
    }

    public static final class BiomeConfig {

        public boolean enabled = true;

        public double temperatureMultiplier = 100.0;
        public double temperatureOffset = 50.0;

        public Map<String, Double> overrides = new LinkedHashMap<>();
    }

    public static final class WeatherConfig {

        public boolean enabled = true;
        public boolean requiresSkyExposure = true;

        public double rainCooling = 10.0;
        public double snowfallCooling = 15.0;
        public double thunderCooling = 5.0;
    }

    public static final class TimeConfig {

        public boolean enabled = true;
        public boolean requiresSkyExposure = true;

        public double nightCooling = 10.0;
        public double dayWarming = 0.0;
    }

    public static final class WaterConfig {

        public boolean enabled = true;

        public double touchingWaterCooling = 10.0;
        public double submergedCooling = 20.0;

        public double wetnessDurationSeconds = 30.0;
        public double maximumWetnessCooling = 10.0;
    }
}
