# Repository Guidelines

SFM Wireless Extend: a NeoForge 1.21.1 addon for Super Factory Manager (SFM) adding wireless antennas.
`docs/DESIGN.md` is the gameplay source of truth; record design decisions the user confirms there in the
same session. Reply to the user in plain Chinese, conclusion first.

## Layout

- `src/main/java/dev/sfmwirelessextend/` — `antenna/` (block, block entity, reach logic, index),
  `territory/` (claim rule; `FtbChunksClaims` is the only class that may import FTB types and is loaded
  only when `ftbchunks` is present), `mixin/` (SFM hooks), `registry/`, `gametest/`.
- `src/main/resources/` — assets, data, mixin config; `src/main/templates/` — `neoforge.mods.toml` template.
- `src/test/java/` — JUnit tests for pure logic.
- `tools/art/` — Python scripts that draw the antenna textures/models, the logo (`logo.py`), the upgrade items (`upgrades.py`) and previews (needs numpy +
  pillow; `export_antenna.py` writes into `src/main/resources`). Edit the scripts, not the PNGs.

## Branches

GitHub `GregXu247/SFM-Wireless-Extend`. `main` = Minecraft 1.21.1 NeoForge; `mc/1.20.1` (Forge, MDG Legacy)
and `mc/26.1.2` (NeoForge, Java 25) are ports with their own AGENTS.md section on the differences. Make
gameplay changes on `main` first, then carry them to each `mc/*` branch (cherry-pick, adapt) and rerun that
branch's tests. Local checkouts of the port branches live in `.claude/worktrees/` (git-ignored).

## Build & test

Always `export GRADLE_USER_HOME=$HOME/.cache/gradle`. Gradle runs on its provisioned Temurin 21
(`gradle/gradle-daemon-jvm.properties`, auto-detect off): the system OpenJDK 21 on this host cannot
compile `--release 21`. Do not install another JDK.

- `./gradlew build` — compile, unit tests, jar.
- `./gradlew runGameTestServer` — end-to-end GameTests with a real SFM manager. Run long commands in the
  background with a time limit.

## SFM coupling

- Build pin: SFM `4.34.0` via Modrinth version id `HWz24fIm` (the bare version number resolves to a Forge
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
  `CableNetworkManager.onCablePlaced/onCableRemoved` from its own `onPlace/onRemove`.

## Releasing

1. Bump `mod_version` on every branch, run `./gradlew clean build runGameTestServer` on each and check the
   log line. Jars are named `sfm_wireless_extend-<mc>-<version>.jar`.
2. Write `docs/release/changelog-<version>.md`, then upload each jar with
   `tools/release/upload-curseforge.sh <jar> <mc> <changelog> [beta|release]` (CurseForge project 1863544;
   the token is fetched from the AI vault on us at run time, never put on the command line), and
   `tools/release/upload-modrinth.sh <jar> <mc> <changelog> [beta|release]` (Modrinth project `dcY2WgeA`).
3. Tag each branch `v<version>+mc<mc>` and push the tags. Ask the user before uploading: it publishes.

## Rules

- Player-visible text uses lang keys with matching `en_us` and `zh_cn` entries.
- Balance values (ranges, etc.) live in `ServerConfig` with validated bounds.
- FTB Chunks/Teams/Library are All Rights Reserved: compile-only, never bundled.
- Conventional Commits. Keep runs, logs and jars untracked.
- Never deploy an untested jar into the user's ATM10 world; back up the world first.
