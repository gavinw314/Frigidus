package dev.frigidus.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InsulationConfig {

    public int configVersion = 1;

    public boolean enabled = true;
    public boolean enableExternalEquipmentProviders = true;

    public double defaultArmorInsulation = 1.0;
    public double insulationMultiplier = 1.5;
    public double maximumInsulation = 80.0;

    public GroundInsulationConfig groundInsulation =
            new GroundInsulationConfig();

    public Map<String, Double> items = new LinkedHashMap<>();
    public List<NbtRule> nbtRules = new ArrayList<>();

    public InsulationConfig() {
        items.put("minecraft:leather_helmet", 4.0);
        items.put("minecraft:leather_chestplate", 4.0);
        items.put("minecraft:leather_leggings", 4.0);
        items.put("minecraft:leather_boots", 4.0);

        items.put("magistuarmory:coif", 3.0);
        items.put("magistuarmory:pantyhose", 3.0);
        items.put("magistuarmory:gambeson_chestplate", 6.0);
        items.put("magistuarmory:gambeson_boots", 6.0);
        items.put("magistuarmory:brigandine_chestplate", 4.0);
        items.put("magistuarmory:cuirassier_boots", 3.0);
        items.put("magistuarmory:cuirassier_leggings", 3.0);
        items.put("magistuarmory:lamellar_boots", 3.0);

        items.put("thirtyyearswar:baroque_buff_coat", 6.0);
        items.put("thirtyyearswar:baroque_buff_waistcoat", 4.0);
        items.put("thirtyyearswar:baroque_officer_doublet", 4.0);
        items.put("thirtyyearswar:baroque_breeches_boots", 4.0);
        items.put("thirtyyearswar:baroque_riders_breeches_boots", 4.0);
        items.put("thirtyyearswar:baroque_skirt_boots", 4.0);
        items.put("thirtyyearswar:baroque_apron_skirt_boots", 4.0);

        items.put("bewitchment:alchemist_hat", 2.0);
        items.put("bewitchment:alchemist_hood", 4.0);
        items.put("bewitchment:alchemist_robes", 5.0);
        items.put("bewitchment:alchemist_pants", 4.0);

        items.put("bewitchment:hedgewitch_hat", 2.0);
        items.put("bewitchment:hedgewitch_hood", 4.0);
        items.put("bewitchment:hedgewitch_robes", 5.0);
        items.put("bewitchment:hedgewitch_pants", 4.0);

        items.put("bewitchment:besmirched_hat", 2.0);
        items.put("bewitchment:besmirched_hood", 4.0);
        items.put("bewitchment:besmirched_robes", 5.0);
        items.put("bewitchment:besmirched_pants", 4.0);

        items.put("winteroverhaul:green_winter_hat", 5.0);
        items.put("winteroverhaul:yellow_winter_hat", 5.0);
        items.put("winteroverhaul:red_winter_hat", 5.0);
        items.put("winteroverhaul:cyan_winter_hat", 5.0);

        items.put("winteroverhaul:green_scarf", 5.0);
        items.put("winteroverhaul:yellow_scarf", 5.0);
        items.put("winteroverhaul:red_scarf", 5.0);
        items.put("winteroverhaul:cyan_scarf", 5.0);

        items.put("winteroverhaul:top_hat", 2.0);
        items.put("winteroverhaul:skates", 2.0);

        items.put("create:cardboard_helmet", 2.0);
        items.put("create:cardboard_chestplate", 2.0);
        items.put("create:cardboard_leggings", 2.0);
        items.put("create:cardboard_boots", 2.0);

        items.put("friendsandfoes:wildfire_crown", 6.0);

        NbtRule decorationRule = new NbtRule();

        decorationRule.item = "*";
        decorationRule.equipmentSlot = "chest";
        decorationRule.nbtPath = "ArmorDecoration.Items[*].name";
        decorationRule.additionalInsulation = 4.0;

        decorationRule.allowedValues.addAll(List.of(
                "thirtyyearswar:baroque_waist_sash",
                "thirtyyearswar:baroque_shoulder_sash",
                "magistuarmory:hood",
                "thirtyyearswar:baroque_cloak",
                "thirtyyearswar:court_robe",
                "thirtyyearswar:baroque_open_cloak",
                "thirtyyearswar:baroque_panel_cloak"
        ));

        nbtRules.add(decorationRule);
    }

    public static final class GroundInsulationConfig {

        public boolean enabled = true;

        public Map<String, Double> blocks = new LinkedHashMap<>();

        public GroundInsulationConfig() {
            blocks.put("#minecraft:wool", 4.0);
            blocks.put("#minecraft:wool_carpets", 4.0);
            blocks.put("#minecraft:carpets", 4.0);
            blocks.put("minecraft:moss_carpet", 2.0);
        }
    }

    public static final class NbtRule {

        public String item = "*";
        public String equipmentSlot = "chest";

        public String nbtPath = "";

        public List<String> allowedValues = new ArrayList<>();
        public List<String> excludedValues = new ArrayList<>();

        public double additionalInsulation = 4.0;
    }
}