# Repository Guidelines

SFM Wireless Extend: a NeoForge addon (this branch `mc/26.1.2`: Minecraft 26.1.2; `main` is the 1.21.1 line) for Super Factory Manager (SFM) adding wireless antennas.
`docs/DESIGN.md` is the gameplay source of truth; record design decisions the user confirms there in the
same session. Reply to the user in plain Chinese, conclusion first.

## Layout

- `src/main/java/dev/sfmwirelessextend/` — `antenna/` (block, block entity, reach logic, index),
  `territory/` (claim rule; `FtbChunksClaims` is the only class that may import FTB types and is loaded
  only when `ftbchunks` is present), `mixin/` (SFM hooks), `registry/`, `gametest/`.
- `src/main/resources/` — assets, data, mixin config; `src/main/templates/` — `neoforge.mods.toml` template.
- `src/test/java/` — JUnit tests for pure logic.
- `tools/art/` — Python scripts that draw the antenna textures/models and render previews (needs numpy +
  pillow; `export_antenna.py` writes into `src/main/resources`). Edit the scripts, not the PNGs.

## Build & test

Always `export GRADLE_USER_HOME=/home/linus/.cache/gradle`. Gradle runs on a provisioned Temurin 25
(`gradle/gradle-daemon-jvm.properties` with an explicit foojay `toolchainUrl`, auto-detect off). Do not
install another JDK. Stack: NeoForge 26.1.2.130, ModDevGradle 2.0.150, Gradle 9.2.1, Java 25, Mojang names
(no Parchment; 26.1 is unobfuscated).

- `./gradlew build` — compile, unit tests, jar.
- `./gradlew runGameTestServer` — end-to-end GameTests with a real SFM manager. Run long commands in the
  background with a time limit.

## SFM coupling

- Build pin: SFM `4.34.0` via Modrinth version id `tAxE7U7F` (the NeoForge 26.1.2 build; the bare version number resolves to a Forge
  build). Runtime range in mods.toml is a lower bound only.
- The mixin `CableNetworkMixin` targets `CableNetwork#isAdjacentToCable` and `CableNetwork#getCapability`.
  On every SFM upgrade, re-read those methods and `SFMBlockCapabilityDiscovery#discoverCapabilityFromNetwork`
  (cache lookup happens before the connection test) and rerun the GameTests before raising the pin.
- The mixin `LabelGunPlannerMixin` wraps the single `LabelGunPlanTargets.getTargets(Level, packet)` call in
  `LabelGunPlanner#getLabelGunPlan` (MixinExtras `@ModifyExpressionValue`); the planner runs on both sides.
- Lowest SFM verified on the 1.21.1 line: 4.29.0 (all GameTests pass). Check an older/newer SFM without
  editing files: `./gradlew runGameTestServer -Psfm_modrinth_version=<id> -Psfm_version=<v> '-Psfm_version_range=[<v>,)'`.
  Gradle exits 0 even when the server fails to start: read the log for `All N required tests passed`.
- The antenna joins SFM's cable network by implementing `ICableBlock` and calling
  `CableNetworkManager.onCablePlaced/onCableRemoved` from its own `onPlace/affectNeighborsAfterRemoval`.

## Rules

- Player-visible text uses lang keys with matching `en_us` and `zh_cn` entries.
- Balance values (ranges, etc.) live in `ServerConfig` with validated bounds.
- FTB Chunks/Teams/Library are All Rights Reserved: compile-only, never bundled.
- Conventional Commits. Keep runs, logs and jars untracked.
- Never deploy an untested jar into the user's ATM10 world; back up the world first.

## 26.1.2 specifics (vs the 1.21.1 line)

- Renames/API: `ResourceLocation` -> `Identifier`, `ValueInput/ValueOutput` for block-entity data,
  `useItemOn` returns `InteractionResult`, `onRemove` -> `affectNeighborsAfterRemoval`, `new BlockEntityType<>(...)`,
  `ClientPacketDistributor`, tooltip via `Consumer<Component>`. Items need `assets/<ns>/items/*.json`; recipe
  ingredients are plain strings (`"#c:tag"` / `"ns:item"`).
- GameTests are data-driven: `gametest/ModGameTests` registers test functions (`RegisterEvent` on
  `TEST_FUNCTION`) and `FunctionGameTestInstance`s (`RegisterGameTestsEvent`), only when NeoForge enables
  GameTests. The old `batch` = a separate test environment (`config_range`). Add a test by adding it to its
  class's `register(...)`.
- FTB Chunks/Teams/Library 26.1.2.x are compile-only (`26.1.2.11` / `26.1.2.5` / `26.1.2.12`), never bundled.
