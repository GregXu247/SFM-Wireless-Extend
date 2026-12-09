# SFM Wireless Extend

Super Factory Manager（SFM）的附属模组：**无线天线**让管理器不接线缆也能访问远处打了标签的方块。

- 天线接在管理器的线缆网上（或直接贴着管理器）。
- 磁盘里打了标签、并且在天线范围内的方块，算作已连接。
- 三个等级：基础（16 格）、高级（48 格）、维度（整个维度）。
- 装了 FTB Chunks 时，只能访问无主区块和天线主人同队的领地。

完整规则见 [docs/DESIGN.md](docs/DESIGN.md)。

## 环境

Minecraft 1.20.1 / Forge 47.x（Java 17）/ SFM 4.34.0 及以上（本分支 `mc/1.20.1`；NeoForge 1.21.1 在 `main`）。编译固定在 SFM 4.34.0 的 1.20.1 版。

## 构建

```bash
export GRADLE_USER_HOME=/home/linus/.cache/gradle
./gradlew build              # 编译、单元测试、打包，产物在 build/libs/
./gradlew runGameTestServer  # 游戏内自动测试（真实 SFM 管理器 + 箱子）
```
