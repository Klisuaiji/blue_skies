# Blue Skies: Redux

> 欢迎来到 Blue Skies: Redux
>
> 在此之前，你必须得了解我们的协议许可
>
> 这不仅是一个移植项目，更是一个在原版基础上再开发优化项目。

An unofficial Minecraft **1.21.1 / NeoForge** continuation of [Blue Skies](https://gitlab.com/modding-legacy/blue-skies),
the exploration mod that adds two alien dimensions — **Everbright** and **Everdawn**.

> **All Rights Reserved.** This repository is not open source. Read [LICENSE](LICENSE) before you
> clone, fork, build or download anything from it. Commercial use is refused, and redistributing
> compiled artifacts is not permitted. The repository's own terms, and the fact that the ported
> artifacts contradict the original All Rights Reserved licence of Blue Skies, are stated there
> in full.

---

## 发布：1.0.0-alpha1（首个发布候选）

我正式向您发布 **Blue Skies: Redux** 的第一个版本！在几周内我完成了 Blue Skies 的初步适配工作，
使其能在 Minecraft 1.21.1 / NeoForge 上运行。这是第一个发布候选（Alpha1），仍有关卡和细节在修，
我正在收集问题。

**这一版与原版的差异（已实机验证的部分）**

- 完整移植到 1.21.1 / NeoForge 21.1.x：注册表、实体、方块、物品、菜单、网络包、世界生成全部重写适配。
- 数据结构迁移：物品组件取代 NBT、数据包目录改为 1.21 的单数形式、附着类型取代 capability。
- 内置 Structure Gel API 子集，**不再需要额外安装 gel 模组**。
- 中文文本覆盖全部 1273 条 Blue Skies 词条；凝胶方块与建筑工具文案此前挂在 `structure_gel` 前缀上，
  游戏里读不到，现已并入 `blue_skies_gel` 命名空间并补齐中文。
- 原版依赖门禁：启动时校验 `blue_skies-1.20.4-1.3.32.jar` 的哈希，校验通过但**从不加载**。

**本版修复的实机崩溃/渲染问题**

- 悬挂告示牌（hanging sign）渲染时客户端空指针崩溃 —— 自定义 `WoodType` 未注册进 `WoodType.register`。
- 盔甲穿上后变成紫红"缺失贴图" —— 贴图路径被拼成 `textures/models/armor/armor/...`。
- 内建 legacy 美术资源包从未被注册，导致其承载的盔甲图层贴图在游戏里不可见。

**已知问题（下一版处理）**

- `Starlit Crusher` 用命令召唤后长时间不行动，疑似还缺少结构内的激活条件。
- `charoite` 剑的第一人称手持模型显示异常（贴图文件存在，尚未定位到是模型 UV 还是渲染层问题）。

**安装**

1. `mods/` 放入 `blue_skies_redux-1.0.0-alpha1.jar`；
2. 在 `mods` **同级**建 `blue_skies_original/`，放入未改动的 `blue_skies-1.20.4-1.3.32.jar`；
3. 启动即可；`config/blue_skies-common.toml` 里 `require_original_mod = true` 是默认值。


## Before you start: read the licence

This project exists so that the original mod can be played and studied on the current Minecraft
version. It is not a re-release, and it is not a licence to redistribute Blue Skies.

- The original code, art, models, sounds and every other asset belong to Modding Legacy and their
  respective rights holders. Porting does not transfer ownership.
- The repository is published under an **All Rights Reserved** notice: personal play and study only.
- Forking the repository or running any git operation on it means you have read, understood and
  accepted the risks that come with it.
- Downloading the ported artifacts means you understand that they conflict with the upstream
  All Rights Reserved terms.

Full statement: [LICENSE](LICENSE).

## What this is

Blue Skies: Redux takes the 1.20.4 sources of Blue Skies, which were recovered by decompiling the
published jar, and rebuilds them for Minecraft 1.21.1 on NeoForge. Because the starting point is
decompiled code rather than the original repository, the work is not a mechanical version bump:

- **Porting** — every registration, entity, block, item, menu, network payload and world generation
  feature has been re-checked against the 1.21.1 API and its Mojang-mapped names.
- **Repair** — code that silently compiled but behaved differently on the new version has been
  corrected: data components replacing item NBT, payload-based networking, attachment types replacing
  capabilities, the 1.21 data pack folder layout, and the changed chunk generation pipeline.
- **Re-development** — decompiled output is treated as a starting point, not as a target. Classes
  are merged, renamed, documented and reorganised so the project can be maintained and extended
  instead of merely surviving.

### Contents

| Category | Count |
| --- | --- |
| Blocks | 451 |
| Items (excluding generated block items) | 269 |
| Entity types | 48 |
| Journal entries (in-game guide) | 81 |
| Structures | village, dungeon and biome-specific sets, plus 500+ structure NBT templates |
| Dimensions | Everbright, Everdawn |

Highlights: two dimensions with their own biomes, terrain shape, sky and ambience; four dungeon
bosses with bespoke AI; a full equipment progression (arcs, spears, shields, tools and armour);
village professions and trades; the journal, alchemy, food preparation and toolbox systems; and
a Structure Gel API subset embedded directly in the jar so no second mod has to be installed.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.265 or newer |
| Java | 21 |
| Original Blue Skies | `blue_skies-1.20.4-1.3.32.jar`, SHA-256 `2b26ab48…4d97dfe412` — **required to start** |
| Structure Gel | Not required — the needed API subset ships inside this jar |

## Remaster rules

Redux is a remaster, not a standalone re-release. It only runs on top of a genuine copy of the
original 1.20.4 artifact, which it uses as proof of entitlement and never executes:

- The original is **verified, not loaded**. Nothing is taken from it — no classes, mixins, assets,
  data or registrations — so none of its features are injected into the game.
- The dependency list the original declares for itself (`structure_gel`, `neoforge 20.4`,
  `minecraft 1.20.4`) is **ignored on purpose**. Redux neither satisfies nor re-checks it.
- If the original is missing and `require_original_mod` is true, startup stops with an error that
  names the required file, its digest and where to put it.
- The original is reported in the log as `Blue Skies (Original 1.20.4) 1.3.32 [verified, not
  loaded]`, which is the only way it appears — it cannot be a real mod entry, because it declares
  the same mod id (`blue_skies`) and rejects Minecraft 1.21.x in its own metadata.

### Why the jar is not placed in `mods/`

Both jars declare `modId="blue_skies"`. Dropping the 1.20.4 jar into `mods/` therefore either
collides with Redux or aborts the launcher on its `minecraft [1.20.4,1.21)` requirement. Redux
detects that mistake, refuses to start, and tells you to move the file to `blue_skies_original/`.

## Installation (players)

1. Install NeoForge 21.1.265+ for Minecraft 1.21.1.
2. Create a folder named `blue_skies_original` next to your `mods` folder and put
   `blue_skies-1.20.4-1.3.32.jar` (the untouched official release) in it.
3. Put `blue_skies_redux-<version>.jar` into `mods`.
4. Start the game once. `config/blue_skies-common.toml` is generated with the defaults below;
   the game will not start if the original artifact is missing.

### Configuration defaults

| Key (section `Compatibility`) | Default | Effect |
| --- | --- | --- |
| `require_original_mod` | `true` | Refuse to start without the original artifact; `false` only logs a warning |
| `allow_structure_breaking` | `false` | When off, blocks inside `blue_skies` structures cannot be broken |
| `allow_other_tools` | `false` | When off, tools from other mods are slowed down by the progression gate |

The internal mod id is still `blue_skies`. It is kept on purpose: changing it would break every
existing world, data pack, structure template and config that refers to `blue_skies:` ids, for no
functional gain. "Redux" is the project identity, not a new namespace.

## Building from source

Requires **JDK 21**; the Gradle toolchain is pinned in `build.gradle`.

```bash
./gradlew build        # -> build/libs/blue_skies_redux-<version>.jar
./gradlew runClient    # development client
./gradlew runServer    # development server (accept run/eula.txt first)
./gradlew runData      # regenerate src/generated/resources
```

The first build downloads NeoForge, Minecraft and the decompiled sources, so it needs network
access and a few minutes. If your network cannot reach `maven.neoforged.net`, put the official
mirror `https://neoforged.forgecdn.net/releases` first in `settings.gradle` and `build.gradle`;
the project itself does not depend on any particular mirror.

## Repository layout

```
src/main/java/com/legacy/blue_skies/
  BlueSkies.java          mod entry point, config, event wiring
  registries/             one class per registry: items, blocks, entities, biomes, worldgen, ...
  blocks/                 block behaviour, grouped by natural / construction / dungeon / portal
  block_entity/           container and logic block entities
  entities/               hostile, passive, bosses, projectiles, villager AI
  items/                  tools, weapons, arcs, buckets, block items
  crafting/               recipes, ingredients, toolbox handling
  data/                   data managers, codecs, data generation providers
  world/                  chunk generators, biome providers, features, surface rules
  client/                 renderers, models, screens, particles, audio, sky
  network/                payload definitions (client to server, server to client)
  mixin/                  the small set of mixins the mod still needs
  lib/gel/                embedded Structure Gel API subset (renamed package)
src/main/resources/
  assets/blue_skies/      models, blockstates, textures, lang, sounds, journal UI
  assets/blue_skies_gel/  gel blockstates, item models and lang (block ids live here)
  assets/structure_gel/   gel block models and textures, referenced by those blockstates
  data/blue_skies/        recipes, loot tables, tags, worldgen, structures, advancements
```

The gel assets are split on purpose: the embedded API registers its blocks under
`blue_skies_gel`, so blockstates and item models must sit in that namespace, while the models
the blockstates point at keep the `structure_gel:` paths they were authored with.

Design rules the code follows — please keep them when contributing:

- Registries are declared once, in `registries/`, and dispatched from `SkiesRegistry`.
- Data-driven content (recipes, loot, worldgen, structures) lives in JSON under `data/`.
- Anything touching `net.minecraft.client` lives in `client/` and only runs client side.
- Mixins are a last resort; prefer events, capabilities, access transformers or data hooks.

## Status and known limitations

Blue Skies: Redux is a work in progress. It is stable enough to load, generate its dimensions and
play, but it is not a finished product:

- Bosses, dungeons and structure generation are the areas that need the most in-game testing.
- Compatibility with other dimension, biome and world generation mods is untested.
- Balance values, sounds and polish may still differ from the original mod.
- Only 1.21.1 is supported. There is no plan to target other versions.
- The mod is not distributed through Modrinth or CurseForge, and never will be under this licence.

### What the 1.21.1 port has been verified against

The review that produced this fork checked the port against NeoForge 21.1.265, not only against the
compiler. The following was run before every push:

| Check | Result |
| --- | --- |
| `./gradlew build` | passes, produces `blue_skies_redux-<version>.jar` |
| `./gradlew runServer` | dedicated server reaches `Done (2.6s)` with all mixins applied |
| Registry audit | every `RegisterEvent` branch reaches a `Skies*` class; no double registration |
| Dimension generation | `blue_skies:everbright` and `blue_skies:everdawn` generate and save real chunks |
| Entities | hostile, passive, villager and boss entities summon with attributes and goals intact |
| Items and blocks | mod items resolve by id, equip, and their block forms place and drop correctly |
| Networking | payloads register and dispatch in both directions on the 1.21 payload API |
| Data files | all reload listeners load the shipped data (recipes, journal, tool handles, fuels) |

Nothing in this table replaces playing the mod. It establishes that nothing crashes on load and that
the registries, worldgen and data plumbing are wired correctly.

When something is wrong, a log or a crash report is worth more than a description. See
[CONTRIBUTING.md](CONTRIBUTING.md) and the issue templates.

## Compiler warnings

The build is warning-free by default, and `-Xlint:removal` is always on so that APIs Mojang marked
for removal fail loudly instead of rotting quietly.

The decompiled sources do call around 93 vanilla accessors that 1.21.1 deprecated without a public
replacement (`BlockState#rotate`, `Level#getSeaLevel`, `ItemBlockRenderTypes#setRenderLayer`,
`Entity#isPushedByFluid`, and so on), plus a large number of erased generics. They are not hidden:
run the full audit when you touch ported code.

```bash
./gradlew -PportLint compileJava --rerun-tasks | grep ': warning:'
```

Raw-type (`unchecked`) diagnostics are excluded from the default build because re-typing
decompiled generics is a separate project; deprecated ones are excluded for the same reason but
are one flag away.

## Contributing

Bug reports, porting fixes, cleanups and documentation are welcome. Read
[CONTRIBUTING.md](CONTRIBUTING.md) first; it covers the coding conventions, the build and test
commands, and the rules for mixins, registries and client-side code. Pull requests use
`.github/PULL_REQUEST_TEMPLATE.md`, and issues use the Bug / Feature / Question forms.

## Credits

- **Modding Legacy** — original Blue Skies: KingPhygieBoo, Silver_David, Lachney and contributors.
- **Structure Gel** — Silver_David, KingPhygieBoo, Jonathing. The API subset needed by Blue Skies
  is embedded here under `com.legacy.blue_skies.lib.gel`.
- **Kulisajii (苦力酸菌)** — decompilation, 1.21.1 port, repair and maintenance of this repository.
- **Minecraft, NeoForge and Mojang** — the platform this port runs on. Not affiliated.

Upstream project: <https://gitlab.com/modding-legacy/blue-skies>

## Licence

All Rights Reserved. Personal play and study only; commercial use is refused; redistribution of
compiled artifacts is not permitted. The authoritative statement, including the original
declaration by Kulisajii, is in [LICENSE](LICENSE).
