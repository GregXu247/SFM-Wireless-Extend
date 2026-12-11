**Wireless antennas for [Super Factory Manager (SFM)](https://www.curseforge.com/minecraft/mc-mods/super-factory-manager).** Your manager can reach labelled blocks without running cables to every machine.

![Three antenna tiers; the labelled furnace and chest are reached wirelessly](https://raw.githubusercontent.com/GregXu247/SFM-Wireless-Extend/main/docs/antenna-tiers.png)

*Unofficial addon. Super Factory Manager is required.*

## What it adds

**Wireless Antenna.** SFM sees it as a cable. Put it on the manager's cable network, or right next to the manager. Any labelled block inside the antenna's reach counts as connected, exactly as if a cable touched it. Blocks that already touch cables behave as before.

| Tier | How | Reach (default) |
|---|---|---|
| Basic | Craft the antenna | 16 blocks along each axis |
| Advanced | Right-click it with an *Advanced Antenna Upgrade* | 48 blocks along each axis |
| Dimensional | Right-click it with a *Dimensional Antenna Upgrade* | The whole dimension (loaded chunks only) |

- Several antennas on one network add their reach together.
- Wireless access never loads chunks.

**Batch labelling without cables.** Hold SFM's *contiguous* key while using the label gun. Every block of the clicked type within your chosen radius gets the label, cabled or not. Pick the radius (0–16, default 8) with the slider in the label gun screen. 0 keeps SFM's own behaviour.

**Claims are respected (FTB Chunks, optional).** An antenna only reaches unclaimed chunks and chunks owned by its owner's team; allies are optional in the config. Blocks it may not reach are skipped and listed in the manager's log.

## Config

`sfm_wireless_extend-server.toml`: `antenna.basicRange`, `antenna.advancedRange`, `territory.allowAllyClaims`, `labelGun.maxBatchRadius`.

## Versions

| Minecraft | Loader | SFM |
|---|---|---|
| 1.21.1 | NeoForge | 4.29.0+ |
| 1.20.1 | Forge | 4.34.0+ |
| 26.1.2 | NeoForge | 4.34.0+ |

This addon hooks into SFM's internals, so a future SFM update can break it. New SFM versions are tested before the supported range is widened. Please report problems on [GitHub](https://github.com/GregXu247/SFM-Wireless-Extend/issues).

---

Source and license (MIT): [GitHub](https://github.com/GregXu247/SFM-Wireless-Extend)
