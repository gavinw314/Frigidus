
# Frigidus

A highly configurable cold survival system for Minecraft (Fabric).

Frigidus is a HIGHLY configurable temperature system designed to make cold environments more challenging without being annoying.

### Temperature

- Biome-based environmental temperatures
- Rain, snowfall, and thunder cooling
- Day and night temperature modifiers
- Water exposure and lingering wetness
- Warming and cooling rates controlled via config

### Heating and Cooling

- Block warmth calc. by light level
- Distance-based heating falloff
- Contact based cooling from cold blocks
- Held items and blocks can provide warmth
- Can support custom blocks and modded heating sources

### Insulation

- Equipment-based insulation (all configurable)
- NBT based insulation rules
- Standing on wool blocks and carpets provides insulation
- Optional Trinkets integration
- Support for modded equipment
- Configurable insulation multipliers and limits

### Cold Punishments

Cold temperatures gradually reduce movement and mining speed through attribute modifiers (default config below)

| Stage | Warmth Threshold | Movement Speed | Mining Speed |
| --- | --- | --- | --- |
| Normal | 80% or above | 100% | 100% |
| Chilly | Below 80% | 95% | 95% |
| Cold | Below 60% | 85% | 85% |
| Freezing | Below 40% | 75% | 75% |
| Hypothermia | Below 20% | 60% | 60% |

Punishment stages are fully configurable, including their activation thresholds, attribute modifiers, status effects, and direct damage.

Potion effects and hypothermia damage are disabled by default but can be enabled through config
