[English](README.md) | **简体中文**

<img src="src/main/resources/logo.png" width="128" align="right" alt="logo">

# SFM 无线扩展（SFM Wireless Extend）

[Super Factory Manager（SFM）](https://github.com/TeamDman/SuperFactoryManager) 的非官方附属模组：
**无线天线**让管理器不用拉线缆，也能访问远处打了标签的方块。

## 功能

- **无线天线**：SFM 把它当线缆看，接在管理器的线缆网上或直接贴着管理器即可。打了标签、并且在天线范围内的
  方块，算作已连接，跟贴着线缆一样。用线缆连着的方块保持 SFM 原版行为。
- **三个等级**

  | 等级 | 获得方式 | 覆盖范围（默认） |
  |---|---|---|
  | 基础 | 合成天线 | 各方向 16 格 |
  | 高级 | 拿「高级天线升级」右键天线 | 各方向 48 格 |
  | 维度 | 拿「维度天线升级」右键天线 | 整个维度（仅已加载的区块） |

  一个网里可以放多个天线，范围叠加。无线访问不会加载区块。
- **哪里都能装**：底座吸在你点击的那一面，地上、墙上、天花板都行，跟末地烛一样。
- **不接线缆也能批量贴标签**：按住 SFM 的批量键用标签枪点方块，周围所选范围内的同种方块全部贴上，
  接没接线缆都算。范围在标签枪界面的滑块里选，0～16，默认 8；设为 0 即 SFM 原版行为。
- **尊重领地（FTB Chunks，可选）**：天线只能访问无主区块和天线主人同队的领地（盟友可在配置里放开）。
  不能访问的方块会被跳过，并写进管理器的日志，不会被动。
- 空手右键天线，可以看到等级、范围和主人。

## 合成

- **无线天线**：最上面一排中间放末影之眼；中间一排是铁锭、SFM 线缆、铁锭；最下面一排是铁锭、金块、铁锭。
- **高级天线升级**：钻石、末影珍珠、潜影壳。
- **维度天线升级**：下界之星、钻石、哭泣的黑曜石。

具体摆法在游戏里用 JEI/EMI 查看。

## 服务器配置

`sfm_wireless_extend-server.toml`：

| 配置项 | 默认 | 含义 |
|---|---|---|
| `antenna.basicRange` | 16 | 基础天线覆盖范围，各方向格数（1～512） |
| `antenna.advancedRange` | 48 | 高级天线覆盖范围（1～512） |
| `territory.allowAllyClaims` | false | 是否也能访问把天线主人列为盟友的队伍的领地 |
| `labelGun.maxBatchRadius` | 16 | 玩家能选的批量贴标签范围上限（0 = 关闭此功能） |

## 版本

| Minecraft | 加载器 | SFM | 分支 |
|---|---|---|---|
| 1.21.1 | NeoForge 21.1 | 4.29.0 及以上 | `main` |
| 1.20.1 | Forge 47 | 4.34.0 及以上 | `mc/1.20.1` |
| 26.1.2 | NeoForge 26.1.2 | 4.34.0 及以上 | `mc/26.1.2` |

本模组通过 Mixin 挂钩 SFM 的内部代码，SFM 以后的版本可能使它失效；新的 SFM 版本会先测试，再放宽支持范围。
FTB Chunks 是可选的。

## 构建

```bash
./gradlew build              # 编译、单元测试、打包，产物在 build/libs/
./gradlew runGameTestServer  # 游戏内自动测试（真实的 SFM 管理器）
```

设计文档：[docs/DESIGN.md](docs/DESIGN.md)。

## 许可证

MIT © GregXu247。Super Factory Manager 的作者是 TeamDman（MPL-2.0），本模组与其无隶属关系。
