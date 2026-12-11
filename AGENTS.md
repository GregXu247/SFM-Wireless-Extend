# Repository Guidelines

SFM Wireless Extend: a Forge 1.20.1 addon (branch `mc/1.20.1`; the NeoForge 1.21.1 line is `main`) for Super Factory Manager (SFM) adding wireless antennas.
`docs/DESIGN.md` is the gameplay source of truth; record design decisions the user confirms there in the
same session. Reply to the user in plain Chinese, conclusion first.

## Layout

- `src/main/java/dev/sfmwirelessextend/` — `antenna/` (block, block entity, reach logic, index),
  `territory/` (claim rule; `FtbChunksClaims` is the only class that may import FTB types and is loaded
  only when `ftbchunks` is present), `mixin/` (SFM hooks), `registry/`, `gametest/`.
- `src/main/resources/` — assets, data, mixin config; `src/main/templates/` — `mods.toml` template.
- `src/test/java/` — JUnit tests for pure logic.
- `tools/art/` — Python scripts that draw the antenna textures/models and render previews (needs numpy +
  pillow; `export_antenna.py` writes into `src/main/resources`). Edit the scripts, not the PNGs.

## Build & test

Always `export GRADLE_USER_HOME=$HOME/.cache/gradle`. Gradle itself runs on its provisioned Temurin 21
(`gradle/gradle-daemon-jvm.properties`, auto-detect off); the project compiles and runs on a Temurin 17
toolchain (foojay resolver provisions it into the Gradle home). The system OpenJDK 21 cannot compile
`--release`. Do not install another JDK.
- Build: ModDevGradle *Legacy* `net.neoforged.moddev.legacyforge` 2.0.150, Forge `1.20.1-47.4.10`, Parchment
  2023.09.03. SFM is a `modImplementation` (its 1.20.1 jar is SRG-named; MDG remaps it). MDG Legacy has no
  `unitTest()`, so the test source set borrows the main classpath. Dev mixin config comes from the `mixin { config }`
  block, production from the jar manifest `MixinConfigs`.

- `./gradlew build` — compile, unit tests, jar.
- `./gradlew runGameTestServer` — end-to-end GameTests with a real SFM manager. Run long commands in the
  background with a time limit.

## SFM coupling

- Build pin: SFM `4.34.0` via Modrinth version id `qekx2X3I` (the Forge 1.20.1 build). Runtime range in mods.toml is a lower bound only.
- The mixin `CableNetworkMixin` targets `CableNetwork#isAdjacentToCable` and `CableNetwork#getCapability`.
  On every SFM upgrade, re-read those methods and `SFMBlockCapabilityDiscovery#discoverCapabilityFromNetwork`
  (cache lookup happens before the connection test) and rerun the GameTests before raising the pin.
- The mixin `LabelGunPlannerMixin` wraps the single `LabelGunPlanTargets.getTargets(Level, packet)` call in
  `LabelGunPlanner#getLabelGunPlan` (plain Mixin `@ModifyVariable` at the `STORE` of the `LabelGunPlanTargets` local, capturing the method's
  args; Forge 1.20.1 does not bundle MixinExtras); the planner runs on both sides.
- Only SFM 4.34.0 is verified on the 1.20.1 line. Check an older/newer SFM without
  editing files: `./gradlew runGameTestServer -Psfm_modrinth_version=<id> -Psfm_version=<v> '-Psfm_version_range=[<v>,)'`.
  Gradle exits 0 even when the server fails to start: read the log for `All N required tests passed`.
- The antenna joins SFM's cable network by implementing `ICableBlock` and calling
  `CableNetworkManager.onCablePlaced/onCableRemoved` from its own `onPlace/onRemove`.

## Rules

- Player-visible text uses lang keys with matching `en_us` and `zh_cn` entries.
- Balance values (ranges, etc.) live in `ServerConfig` with validated bounds.
- FTB Chunks/Teams/Library are All Rights Reserved: compile-only, never bundled.
- Conventional Commits. Keep runs, logs and jars untracked.
- Never deploy an untested jar into the user's ATM10 world; back up the world first.

## 1.20.1 differences from the 1.21.1 line

- Label-gun batch radius is stored in the stack NBT key `sfm_wireless_extend:batch_radius` (no data components);
  absent = 8, clamped to 0..16. Networking is a Forge `SimpleChannel` (`network/ModNetwork`).
- Config uses `ForgeConfigSpec` (same keys, defaults, bounds). Resource folders are plural (`recipes`,
  `loot_tables`, `structures`, `tags/blocks`); recipe tags are `forge:`; emissive faces use `forge_data`.
- GameTests: `net.minecraftforge.gametest.GameTestHolder`; the mock player is vanilla's creative `makeMockPlayer()`.

## Known issue

`AntennaShapesTest` fails on a fresh GitHub Actions runner (`ExceptionInInitializerError` caused by
`java.lang.SecurityException` when it first touches `Shapes`), while it passes locally even from a fresh clone.
Likely a signed jar ahead of the unsigned Minecraft classes on the borrowed test classpath. The weekly SFM
check therefore runs only `runGameTestServer`. Unverified; fix when convenient (2026-12-11).
