# Blue Skies: Redux

Minecraft 1.21.1 / NeoForge 版 Blue Skies：探索 Everbright 与 Everdawn 两个异维度，包含地牢、Boss、
村民职业与交易、日志、炼金与完整装备成长线。

> **All Rights Reserved.** 仅供个人游玩与学习，禁止商业使用与再分发编译产物。详见 [LICENSE](LICENSE)。

## 环境

- Minecraft 1.21.1
- NeoForge 21.1.265+
- Java 21

**不需要 Structure Gel 前置模组**：所需的 API 子集已内置在 `com.kulisaiji.blue_skies.lib.gel`。
如果 `mods/` 里残留旧的 1.20.4 `blue_skies` jar，启动时会自动移到与 `mods/` 同级的
`blue_skies_original/`，避免 mod id 冲突；没有该 jar 也能正常启动。

## 安装

1. 安装 NeoForge 21.1.265+。
2. 把 `blue_skies_redux-<version>.jar` 放进 `mods/`。
3. 启动游戏即可。

## 常用命令

- `/blue_skies cleanup_gel <radius>` — 清理旧存档中残留的凝胶方块（需 OP，半径 1–64）。
- `/blue_skies original` — 查看是否发现并移走了原版 jar。
- `/blue_skies loot_bag <runs>` — 战利品表调试（需 OP）。

## 构建

```bash
./gradlew build       # build/libs/blue_skies_redux-<version>.jar
./gradlew runClient   # 开发客户端
./gradlew runServer   # 开发服务端
./gradlew runData     # 重新生成数据
```

CI 会验证产物：单 jar、无独立 Structure Gel 类、gel 资源齐全、mods.toml 只有一个 mod 声明。

## 状态

项目仍在完善：优先实机验证 Boss、地牢与结构生成；与其他维度/地形模组的兼容性尚未测试。
只支持 1.21.1。

## 来源与署名

原作 Blue Skies 由 Modding Legacy 的 KingPhygieBoo、Silver_David、Lachney 等制作；
Structure Gel API 由 Silver_David、KingPhygieBoo、Jonathing 编写（本仓库内置其所需子集）。
1.21.1 移植、修复与维护：Kulisajii（苦力酸菌）。

上游：<https://gitlab.com/modding-legacy/blue-skies>

贡献指南见 [CONTRIBUTING.md](CONTRIBUTING.md)。许可声明见 [LICENSE](LICENSE)。
