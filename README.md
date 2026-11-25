> **重要法律声明**：本仓库是 Blue Skies 面向 Minecraft 1.21.1 / NeoForge 的非官方移植与技术研究项目，不代表 Modding Legacy 官方立场，也不意味着获得其背书。Blue Skies 的原始代码、素材及相关知识产权仍归 Modding Legacy 与各自权利人所有。仓库中的移植工作不构成对上游内容的所有权主张。详情请参阅 [LICENSE](LICENSE)。

# Blue Skies — Minecraft 1.21.1 NeoForge

[English README](README_EN.md)

Blue Skies 是一款以探索与维度冒险为核心的 Minecraft 内容模组，加入了两个风格迥异的维度：**Everbright（永明之地）** 与 **Everdawn（永暗之地）**。两个维度拥有各自的生物群系、资源、生物、结构与探索内容。

本项目以 Blue Skies 上游版本为基础，面向 Minecraft 1.21.1 / NeoForge 进行移植与适配，并以改善新版本下的运行体验、修复移植过程中的问题，以及为后续内容完善提供基础为目标。

> 本项目为非官方项目。原版 Blue Skies 由 [Modding Legacy](https://gitlab.com/modding-legacy/blue-skies) 开发。NeoBlue Skies / 本仓库与原作者及其团队相互独立。

## 核心内容

- **双维度探索**
  - **Everbright**：以永昼氛围为特色的异世界。
  - **Everdawn**：以永暮氛围为特色的异世界。
- **维度专属内容**
  - 独特的生物群系、方块、物品与资源。
  - 维度生物、探索地点与结构。
  - 地牢、首领与阶段性探索内容。
- **世界生成**
  - 维度地形与生物群系生成。
  - 结构放置及相关生成配置。
  - 持续检查地形生成、结构生成与不同环境下的表现。
- **玩法与系统**
  - 维度探索和进度体系。
  - 专属装备、材料及制作内容。
  - 对原有机制进行版本适配与问题修复。

以上内容以原版 Blue Skies 的设计为基础；具体功能是否已在当前移植版本中完整实现，请以实际开发状态和游戏内测试为准。

## 兼容性

| 项目 | 目标版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| Mod Loader | NeoForge |
| NeoForge | 21.1.234+ |
| Java | 21 |

本项目优先保证目标加载器与 Minecraft 版本下的基础运行。与其他维度、生物群系及世界生成模组的兼容性仍需逐项测试；在未经验证前，不保证与所有第三方模组完全兼容。

## 内置组件

本仓库包含 **Structure Gel** 的相关 API 源码，用于支持 Blue Skies 所需的结构与世界生成相关功能。

- [Structure Gel — GitHub](https://github.com/Klisuaiji/structure_gel)

Structure Gel 在当前工程中以内嵌源码形式提供，并非需要用户另外安装的独立前置模组。相关代码与原始项目的权利归各自权利人所有。

## 开发状态

项目仍处于移植与完善阶段。当前及后续工作重点包括：

- 完成 Minecraft 1.21.1 / NeoForge API 适配。
- 检查并修复维度注册、地形生成与生物群系生成问题。
- 验证结构、地牢及相关生成流程。
- 检查实体、物品、方块和进度系统的运行情况。
- 改善游戏内体验，并在条件允许时扩展内容。
- 逐步检查与常见世界生成及生物群系模组的兼容性。

功能实现情况可能随开发进度变化。请以仓库当前代码、提交记录及 Issue 中的信息为准。

## 致谢

- **Modding Legacy** — Blue Skies 原始模组的开发团队。
- **Structure Gel** — 提供原版项目使用的结构与世界生成相关基础设施。
- **Kulisaiji** — 本仓库的移植、适配与维护工作。

原始项目：

- [Blue Skies — Modding Legacy](https://gitlab.com/modding-legacy/blue-skies)

## 版权与许可

Blue Skies 的原始代码、纹理、模型、音效及其他原始素材均归 Modding Legacy 与相应权利人所有。移植与适配工作不改变上游内容的权利归属。

本仓库不授予对第三方原始代码或素材的再分发、修改或商业使用权限。使用、分发或基于上游内容进行二次开发前，必须遵守相应权利人的许可要求。

本仓库自身的许可与使用限制以 [LICENSE](LICENSE) 文件为准。未经明确授权，请勿将本仓库或其内容视为已获准商业化或自由再分发。
