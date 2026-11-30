<p align="center">
  <img src="src/main/resources/assets/frigidus/rounded-icon.png" alt="Frigidus Logo" width="128">
</p>

<h1 align="center">Frigidus</h1>

A highly configurable cold survival system for Minecraft (Fabric).

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green)
![Fabric](https://img.shields.io/badge/Mod_Loader-Fabric-blue)
![Java](https://img.shields.io/badge/Java-17%2B-orange)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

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

Potion effects and hypothermia damage are disabled by default but can be enabled through config.

### Requirements

| Dependency | Requirement |
| --- | --- |
| Minecraft | 1.20.1 |
| Fabric Loader | 0.19.5 or newer |
| Fabric API | Compatible with Minecraft 1.20.1 |
| Java | 17 or newer |

Frigidus is required on the server; clients are optional by default. Enable `requireClientMod` in `general.json` to require a client supporting the v0.3.0 login handshake. `requireCompatibleClientVersion` checks the networking protocol rather than the exact release. Trinkets is optional.

## Configuration

Configuration files are automatically generated in:

`config/frigidus/`

| File | Purpose |
| --- | --- |
| `general.json` | Core temperature system settings |
| `environment.json` | Biome, weather, time, and water temperature |
| `blocks.json` | Block heating, held-item heating, and cooling |
| `insulation.json` | Equipment, ground, and NBT based insulation |
| `punishments.json` | Cold punishment stages and modifiers |
| `client.json` | HUD and screen effect settings |

Reload config changes using:

    /frigidus reload

    /frigidus client reload


## Commands

### Player Commands

| Command | Description |
| --- | --- |
| `/frigidus help` | Display available server commands |
| `/frigidus temperature get` | Display your current warmth |

### Administrative Commands

| Command | Description |
| --- | --- |
| `/frigidus status` | Display server system status |
| `/frigidus status clients` | Display connected client compatibility (operator only) |
| `/frigidus debug` | Display detailed temperature diagnostics |
| `/frigidus temperature get <players>` | Display selected players' warmth |
| `/frigidus temperature set <value> [players]` | Set player warmth |
| `/frigidus temperature add <value> [players]` | Adjust player warmth |
| `/frigidus temperature reset [players]` | Reset player warmth |
| `/frigidus reload` | Reload server configuration |
| `/frigidus config validate` | Validate server configuration files |
| `/frigidus config path` | Display the configuration directory |
| `/frigidus config reset <file> confirm` | Reset an individual configuration file |

### Client Commands

| Command | Description |
| --- | --- |
| `/frigidus client help` | Display available client commands |
| `/frigidus client status` | Display client system status |
| `/frigidus client debug` | Display synchronization and HUD diagnostics |
| `/frigidus client reload` | Reload client configuration |
| `/frigidus client config validate` | Validate client configuration |
| `/frigidus client config path` | Display the client configuration path |
| `/frigidus client config reset confirm` | Reset client configuration |

## Mod Compatibility

Frigidus is designed to support modded content through configurable registry identifiers, block tags, wildcard selectors, equipment providers, and NBT based insulation rules.

Default configuration includes rules for armor from:

- Epic Knights
- Thirty Years War
- Bewitchment
- Winter Overhaul
- Create
- Friends & Foes
- Supplementaries

(These mods are not required dependencies)

## Credits

Developed by **Gavinw314 (BedrockBreaker7)**.

Frigidus includes code and textures derived from Thermite by sparkierkan7, distributed under the MIT License.

## License

Frigidus is licensed under the [MIT License](LICENSE).

You are free to use, modify, and redistribute Frigidus in accordance with the license terms.

Frigidus may be included in modpacks.

### v0.3.0 configuration

Configuration schema 2 automatically migrates schema 1 files, saves a `.bak` copy, and preserves existing values. Future schema versions are rejected rather than overwritten.

- `general.json`: `requireClientMod` (false), `requireCompatibleClientVersion` (true), `logClientHandshakes` (false), `missingClientModMessage`, `incompatibleClientMessage`. Clients without the new login handshake (including v0.2.0) cannot join when required. Settings apply to new connections. Client identity is self-reported, not anti-cheat verification.
- `environment.json`: `consumables.enabled` and `consumables.items` (item IDs to warmth percentage points); `sleeping.enabled` and `sleeping.warmthRestoration`. Both features are disabled by default. Sleep restoration occurs when the server wakes sleepers after a completed sleep cycle.
- `punishments.json`: `notifications.enabled` (false), `cooldownTicks` (600), `notifyOnRecovery` (false). Notices are rate-limited and delivered through the action bar.
- `client.json`: `insulationTooltips` and `coldNotifications` (both true). Tooltips use synchronized server settings when available, or local settings otherwise. Local values on remote servers are labeled as unverified estimates.

`/frigidus status clients` reports the client version and protocol when available; older clients may be detected by their existing temperature channel but their version cannot be verified.
