<img src="src/main/resources/assets/persona_damage_indicator/icon.png" width="144" align="right" alt="Persona Damage Indicator icon">

# Persona Damage Indicator

**Mego** · Fabric · Minecraft Java Edition · [Download the latest release](https://github.com/MEGO874/Persona-Damage-Indicator/releases/latest)

A client-side mod that displays Persona-style damage and healing numbers above mobs and players.

White numbers show how much HP a target lost. Heavy hits get a yellow **CRITICAL!** burst, while healing gets a turquoise **HEAL** label. During a combo, the numbers spread out so you can read each hit. They stay visible through leaves and disappear behind walls.

Your own damage and healing numbers stay hidden in first person. In third person, you can turn them on or off. The configuration file also lets you adjust number size, display range, and the damage threshold for heavy hits.

![Normal damage to a cow, a heavy hit on a golem, and healing on a sheep](docs/combat.png)

**Built with** Fabric Loader 0.20.1, Fabric API, Loom 1.19.7, and Gradle 9.9.3. The mod uses client ticks, Minecraft's built-in `GameRenderer.projectPointToScreen` camera projection, and the [Fabric HUD API](https://docs.fabricmc.net/develop/rendering/hud). It draws indicators in the HUD layer just before the crosshair and checks visibility in world space. The game's global depth state and shaders remain unchanged.

## Installation

| Minecraft Java Edition | Java | Fabric API used for this build |
|---|---|---|
| 1.21.11 | 21 | 0.141.7+1.21.11 |
| 26.1 | 25 | 0.145.1+26.1 |
| 26.2 | 25 | 0.161.1+26.2 |
| 26.3 | 25 | 0.169.0+26.3 |
| 26.4 | 25 | 0.169.3+26.4 |

Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version. Put [Fabric API](https://modrinth.com/mod/fabric-api/versions) and one matching `persona-damage-indicator-1.0.2+mc<version>.jar` in your client profile's `mods` folder. Files ending in `-sources` contain the source code. No server installation is required.

## Configuration

After the first launch, open `config/persona_damage_indicator.json`. Restart the client to apply changes. Missing keys use their default values.

| Key | Default | What it controls |
|---|---|---|
| showSelf | true | Your own damage and healing in third person. Always hidden in first person |
| showPlayers | true | Indicators for other players |
| showMobs | true | Indicators for all other living entities |
| showHealing | true | All increases in HP |
| criticalHp | 8 | Heavy-hit threshold in HP, from 0.1 to 1,000,000 |
| range | 40 | Display radius in blocks, from 4 to 96 |
| scale | 1 | Overall size multiplier, from 0.5 to 2 |

The mod keeps tracking your health in first person so old events do not appear when you switch views. Switching back to first person clears your active indicators. Camera mode has no effect on indicators for other players or mobs.

## Multiplayer testing

Version 1.0.1 was tested on a dedicated vanilla Minecraft 1.21.11 server with two local clients. See the [test procedure and results](MULTIPLAYER.md).

## How it works

1. `client/PersonaClient` connects Fabric events to the tracker and renderer. The entry point runs only on the client. The mod sends no custom network packets.
2. `tracker/CombatTracker` compares the synchronized health values of living targets once per game tick. `HealthHistory` checks both entity IDs and UUIDs, removes entities that disappear, and skips the first reading. A new world or local player resets the queue. The 101st event pushes out the oldest one.
3. `animation/Flight` stores the last known position at 79% of the target's hitbox height, the direction of travel, random X/Z offsets, and the indicator's age. `Motion` scales the indicator up to 130% over 3.5 ticks, then lets it bounce back slightly and settle. It shrinks and fades during the final 20% of its 26-tick lifetime.
4. `render/IndicatorRenderer` interpolates the position, checks the camera direction, and casts a ray toward the target. Leaf-tagged blocks, fluids, entities, and particles let the ray pass through. If only the floating indicator's position is obstructed, the numbers move back to a visible part of the target. Projecting world coordinates onto the screen keeps the indicators facing the camera and readable at a distance while limiting their size up close. `Placement` tries nine positions near the projected point. Indicators can still overlap in dense crowds.
5. `src/art/java/Ink.java` builds a texture atlas from original outlines at build time. White represents damage, yellow **CRITICAL!** bursts mark heavy hits, and mint **HEAL** labels mark recovery. `render/Card` picks one of two burst shapes, rotates each character by −8° to +8°, and scales each character independently. The renderer reuses the atlas. Java2D runs only at build time.
6. `src/platform` contains a small adapter template. `common.gradle` fills in the camera, GUI, and texture pipeline method names and the HUD signature for each release. Minecraft 1.21.11 uses official Mojang mappings and remapping. The 26.x builds use the names shipped with the game.

### What the client can tell

The numbers show actual HP changes rounded to one decimal place. Two HP equal one heart. Multiple changes within a single tick can merge into one event. A hit that absorption hearts fully absorb leaves HP unchanged.

**CRITICAL!** appears when the amount of HP lost reaches the configured threshold. Health changes alone cannot identify the damage source, enchantment, or vulnerability. Servers that hide or replace health values limit accuracy. The mod skips entities that are invisible to the viewer.

## Building and testing

Run Gradle with JDK 25. For Minecraft 1.21.11, also install JDK 21 so Gradle can discover it as a toolchain. Run the following commands in PowerShell from the repository root.

```powershell
.\gradlew.bat "-Pmc=26.4" build
.\build-all.ps1
```

The first command builds one release. The second builds all five in sequence. On Linux or macOS, use `sh gradlew -Pmc=26.4 build`. Build artifacts are in `build/<version>/libs/`. The `build-all.ps1` script also checks the JAR metadata and contents, then copies the installable files to `dist/1.0.2/mods-by-version/`. Both `check` and `build` include the `verifyIndicators` task. To launch a regular development client, use `runClient` instead of `build`.

### Smoke tests

Run `.\gradlew.bat "-Pmc=1.21.11" -Psmoke runClient` for 1.21.11 or change the version to `26.4`. On first launch, complete the accessibility screen if it appears.

The test creates a new flat world in `run-smoke-<version>` and changes the HP of three mobs. It checks an unobstructed view, a wall, foliage, consecutive hits, damage to the player, and a distant target. It saves four frames in `run-smoke-<version>/screenshots` and closes the client. Your main profile's worlds remain untouched. The build prevents packaging an installable JAR with the smoke test flag enabled.

### Icon

The icon is a 512×512 in-game screenshot from Minecraft 1.21.11. To capture it again, run `.\gradlew.bat "-Pmc=1.21.11" -PiconScene runClient`. This creates a separate world in `run-icon`. For the same close-up, set `scale` to 2 in that profile's configuration and the field of view to 42°. The images are saved in `run-icon/screenshots`. Number offsets are randomized.

Mego created this mod with help from Codex. The indicator artwork uses original geometric shapes. The mod includes no game JARs, third-party fonts, or Persona assets.
