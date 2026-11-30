package dev.frigidus.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BlockConfig {

    public int configVersion = 2;

    public HeatingConfig heating = new HeatingConfig();
    public CoolingConfig cooling = new CoolingConfig();

    public static final class HeatingConfig {

        public boolean enabled = true;
        public boolean requireLineOfSight = true;

        public int minimumLightLevel = 4;

        public double heatPerLightLevel = 0.75;
        public double defaultMultiplier = 1.0;
        public double maximumCombinedHeat = 60.0;

        public HeldItemHeatingConfig heldItemHeating =
                new HeldItemHeatingConfig();

        public Map<String, HeatRule> overrides = new LinkedHashMap<>();

        public HeatingConfig() {
            overrides.put("minecraft:magma_block", new HeatRule(5.0, 0.0));
            overrides.put("minecraft:lava", new HeatRule(5.0, 5.0));
            overrides.put("minecraft:campfire", new HeatRule(3.0, 5.0));
            overrides.put("minecraft:soul_campfire", new HeatRule(3.0, 5.0));
            overrides.put("supplementaries:fire_pit", new HeatRule(3.0, 10.0));
            overrides.put("#minecraft:candles", new HeatRule(0.15, 0.0));
            overrides.put("#minecraft:candle_cakes", new HeatRule(0.15, 0.0));
        }
    }

    public static final class HeldItemHeatingConfig {

        public boolean enabled = true;

        public double placedBlockMultiplier = 0.5;

        public Map<String, Double> items = new LinkedHashMap<>();

        public HeldItemHeatingConfig() {
            items.put("minecraft:lava_bucket", 10.0);
        }
    }

    public static final class CoolingConfig {

        public boolean enabled = true;

        public double maximumNearbyCooling = 40.0;
        public double maximumContactCooling = 25.0;

        public Map<String, ColdRule> overrides = new LinkedHashMap<>();

        public CoolingConfig() {
            overrides.put("minecraft:snow", new ColdRule(5.0, 0.0));
            overrides.put("minecraft:snow_block", new ColdRule(8.0, 0.0));
            overrides.put("minecraft:powder_snow", new ColdRule(15.0, 0.0));
            overrides.put("minecraft:ice", new ColdRule(10.0, 2.0));
            overrides.put("minecraft:packed_ice", new ColdRule(10.0, 2.0));
            overrides.put("minecraft:blue_ice", new ColdRule(10.0, 2.0));
            overrides.put("minecraft:frosted_ice", new ColdRule(10.0, 2.0));
        }
    }

    public static final class HeatRule {

        public double multiplier = 1.0;
        public double flatHeat = 0.0;

        public HeatRule() {
        }

        public HeatRule(double multiplier, double flatHeat) {
            this.multiplier = multiplier;
            this.flatHeat = flatHeat;
        }
    }

    public static final class ColdRule {

        public double contact = 0.0;
        public double nearby = 0.0;

        public ColdRule() {
        }

        public ColdRule(double contact, double nearby) {
            this.contact = contact;
            this.nearby = nearby;
        }
    }
}