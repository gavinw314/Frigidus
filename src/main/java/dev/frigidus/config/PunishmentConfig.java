package dev.frigidus.config;

import java.util.ArrayList;
import java.util.List;

public final class PunishmentConfig {

    public int configVersion = 2;

    public boolean enabled = true;
    public NotificationsConfig notifications = new NotificationsConfig();

    public static final class NotificationsConfig {
        public boolean enabled = false;
        public int cooldownTicks = 600;
        public boolean notifyOnRecovery = false;
    }

    public double recoveryHysteresis = 2.0;

    public int effectRefreshIntervalTicks = 20;
    public int effectDurationTicks = 40;

    public List<Stage> stages = new ArrayList<>();

    public enum AttributeOperation {
        ADDITION,
        MULTIPLY_BASE,
        MULTIPLY_TOTAL
    }

    public PunishmentConfig() {
        Stage chilly = new Stage("chilly", 80.0);

        chilly.attributes.add(new AttributeRule(
                "movement_speed",
                "minecraft:generic.movement_speed",
                -0.05,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        chilly.attributes.add(new AttributeRule(
                "block_break_speed",
                "frigidus:block_break_speed",
                -0.05,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        Stage cold = new Stage("cold", 60.0);

        cold.attributes.add(new AttributeRule(
                "movement_speed",
                "minecraft:generic.movement_speed",
                -0.15,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        cold.attributes.add(new AttributeRule(
                "block_break_speed",
                "frigidus:block_break_speed",
                -0.15,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        cold.effects.add(new EffectRule(
                "minecraft:weakness",
                false,
                0
        ));

        Stage freezing = new Stage("freezing", 40.0);

        freezing.attributes.add(new AttributeRule(
                "movement_speed",
                "minecraft:generic.movement_speed",
                -0.25,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        freezing.attributes.add(new AttributeRule(
                "block_break_speed",
                "frigidus:block_break_speed",
                -0.25,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        freezing.effects.add(new EffectRule(
                "minecraft:weakness",
                false,
                0
        ));

        freezing.effects.add(new EffectRule(
                "minecraft:mining_fatigue",
                false,
                0
        ));

        Stage hypothermia = new Stage("hypothermia", 20.0);

        hypothermia.attributes.add(new AttributeRule(
                "movement_speed",
                "minecraft:generic.movement_speed",
                -0.40,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        hypothermia.attributes.add(new AttributeRule(
                "block_break_speed",
                "frigidus:block_break_speed",
                -0.40,
                AttributeOperation.MULTIPLY_TOTAL
        ));

        hypothermia.effects.add(new EffectRule(
                "minecraft:weakness",
                false,
                1
        ));

        hypothermia.effects.add(new EffectRule(
                "minecraft:mining_fatigue",
                false,
                1
        ));

        hypothermia.effects.add(new EffectRule(
                "minecraft:hunger",
                false,
                0
        ));

        hypothermia.damage.add(new DamageRule(
                "hypothermia_damage",
                false,
                1.0,
                100
        ));

        stages.add(chilly);
        stages.add(cold);
        stages.add(freezing);
        stages.add(hypothermia);
    }

    public static final class Stage {

        public String id = "";

        public boolean enabled = true;

        public double threshold = 0.0;

        public List<AttributeRule> attributes = new ArrayList<>();
        public List<EffectRule> effects = new ArrayList<>();
        public List<DamageRule> damage = new ArrayList<>();

        public Stage() {
        }

        public Stage(String id, double threshold) {
            this.id = id;
            this.threshold = threshold;
        }
    }

    public static final class AttributeRule {

        public String id = "";

        public boolean enabled = true;

        public String attribute = "";

        public double amount = 0.0;

        public AttributeOperation operation =
                AttributeOperation.MULTIPLY_TOTAL;

        public AttributeRule() {
        }

        public AttributeRule(
                String id,
                String attribute,
                double amount,
                AttributeOperation operation
        ) {
            this.id = id;
            this.attribute = attribute;
            this.amount = amount;
            this.operation = operation;
        }
    }

    public static final class EffectRule {

        public boolean enabled = true;

        public String effect = "";

        public int amplifier = 0;

        public boolean ambient = false;
        public boolean showParticles = false;
        public boolean showIcon = false;

        public EffectRule() {
        }

        public EffectRule(String effect, int amplifier) {
            this(effect, true, amplifier);
        }

        public EffectRule(
                String effect,
                boolean enabled,
                int amplifier
        ) {
            this.effect = effect;
            this.enabled = enabled;
            this.amplifier = amplifier;
        }
    }

    public static final class DamageRule {

        public String id = "";

        public boolean enabled = false;

        public double amount = 1.0;

        public int intervalTicks = 100;

        public String damageType = "frigidus:hypothermia";

        public DamageRule() {
        }

        public DamageRule(
                String id,
                boolean enabled,
                double amount,
                int intervalTicks
        ) {
            this.id = id;
            this.enabled = enabled;
            this.amount = amount;
            this.intervalTicks = intervalTicks;
        }
    }
}