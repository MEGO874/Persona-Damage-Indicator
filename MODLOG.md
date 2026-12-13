# Persona Damage Indicator
Empty workspace. Fabric Loom 1.19.7, split client source set. Use mod id persona_damage_indicator.
Client-only tick sampling and GameRenderer.projectPointToScreen + Fabric HUD, to isolate changes in 3D pipelines across five releases.
Test in separate project run directories only. No access to user saves or launcher required.

## Compatibility

- Gradle wrapper 9.9.3 runs on Java 25. The 1.21.11 target uses the JDK 21 toolchain and the remap plugin. For 26.x use the non-remapping plugin.
- The local offline Gradle cache was missing metadata for some dependencies. A normal online Gradle run resolved them.
- HudElementRegistry.attachElementBefore(CROSSHAIR) works for the full version range. 26.4 moved the delta value into GuiGraphicsExtractor.partialTicks() and uses GuiPipeline.TEXTURED. The adapter is generated from src/platform.
- HealthHistory is scoped by world, player, id and UUID. The bounded deque stores entity identifiers and last positions, never targets. ClipContext.Block.VISUAL ignores leaves through SightLine.getBlockShape.
- All five build tasks ran verifyIndicators. Screenshots from the isolated development clients belong to dist/screenshots. The open scene shows 3, CRITICAL! 14 and HEAL +4. Solid stone blocks the numbers. Leaves allow them. The extended scene includes two hits 12 ticks apart, a target at about 21 blocks and self damage.
- No external multiplayer servers were used for testing. Timing and values are limited by the server's HP synchronization.

## 1.0.1

First-person self indicators are suppressed at sampling and drawing, including camera switches. HP baselines still update. showSelf controls third-person self indicators.
The localhost dedicated vanilla 1.21.11 trial used two connections. See MULTIPLAYER.md. The fixture runs only when explicitly selected and is excluded from release artifacts.

## 1.0.2

Changed the Java namespace to dev.mego and added author Mego and the Russian short description. The icon is an unedited Minecraft 1.21.11 screenshot from the isolated iconScene run (frame 322). A 64px preview was checked. Release builds start clean to prevent old package entries persisting across namespace migrations. The packaging check compares the icon SHA-256 and metadata and rejects test classes.
