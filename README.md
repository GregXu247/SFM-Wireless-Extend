**English** | [简体中文](README.zh-CN.md)

<img src="src/main/resources/logo.png" width="128" align="right" alt="logo">

# SFM Wireless Extend

An unofficial addon for [Super Factory Manager (SFM)](https://github.com/TeamDman/SuperFactoryManager):
**wireless antennas** let a factory manager reach labelled blocks without running cables to them.

## Features

- **Wireless antenna.** SFM treats it as a cable, so put it on the manager's cable network or right next
  to the manager. Labelled blocks inside an antenna's reach count as connected, just as if a cable
  touched them. Cabled blocks keep SFM's normal behaviour.
- **Three tiers.**

  | Tier | How | Reach (default) |
  |---|---|---|
  | Basic | Craft the antenna | 16 blocks along each axis |
  | Advanced | Right-click the antenna with an *Advanced Antenna Upgrade* | 48 blocks along each axis |
  | Dimensional | Right-click with a *Dimensional Antenna Upgrade* | The whole dimension (loaded chunks only) |

  Several antennas on one network add up. Wireless access never loads chunks.
- **Mount it anywhere.** The base sticks to the face you click (floor, wall or ceiling), like an end rod.
- **Batch labelling without cables.** Hold SFM's *contiguous* key while using the label gun and every block
  of the clicked type within the chosen radius gets the label, whether or not it touches a cable. Pick the
  radius (0–16, default 8) with the slider in the label gun screen; 0 keeps SFM's own behaviour.
- **Claims respected (FTB Chunks, optional).** An antenna only reaches unclaimed chunks and chunks claimed
  by its owner's team (allies optional via config). Blocks it may not reach are skipped and logged in the
  manager, never touched.
- Right-click an antenna with an empty hand to see its tier, reach and owner.

## Recipes

- **Wireless Antenna:** Eye of Ender on top, iron ingot / SFM cable / iron ingot in the middle,
  iron ingot / gold block / iron ingot at the bottom.
- **Advanced Antenna Upgrade:** diamonds, ender pearls and a shulker shell.
- **Dimensional Antenna Upgrade:** a nether star, diamonds and crying obsidian.

Use JEI/EMI in game for the exact shapes.

## Server config

`sfm_wireless_extend-server.toml`:

| Key | Default | Meaning |
|---|---|---|
| `antenna.basicRange` | 16 | Basic reach, blocks along each axis (1–512) |
| `antenna.advancedRange` | 48 | Advanced reach (1–512) |
| `territory.allowAllyClaims` | false | Also reach claims of teams that list the owner as an ally |
| `labelGun.maxBatchRadius` | 16 | Upper limit for the batch-label radius players can pick (0 disables it) |

## Versions

| Minecraft | Loader | SFM | Branch |
|---|---|---|---|
| 1.21.1 | NeoForge 21.1 | 4.29.0 or newer | `main` |
| 1.20.1 | Forge 47 | 4.34.0 or newer | `mc/1.20.1` |
| 26.1.2 | NeoForge 26.1.2 | 4.34.0 or newer | `mc/26.1.2` |

The addon hooks into SFM internals with mixins, so a future SFM release could break it; new SFM versions
are tested before the supported range is raised. FTB Chunks is optional.

## Building

```bash
./gradlew build              # compile, unit tests, jar in build/libs/
./gradlew runGameTestServer  # in-game tests with a real SFM manager
```

Design notes (Chinese): [docs/DESIGN.md](docs/DESIGN.md).

## License

MIT © GregXu247. Super Factory Manager is by TeamDman (MPL-2.0); this addon is not affiliated with it.
