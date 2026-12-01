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
| Structure Gel | Not required — the needed API subset ships inside this jar |

## Installation (players)

1. Install NeoForge 21.1.265+ for Minecraft 1.21.1.
2. Put `blue_skies_redux-<version>.jar` into your `mods` folder.
3. Nothing else is needed; do not install the standalone Structure Gel mod alongside it.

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
  data/blue_skies/        recipes, loot tables, tags, worldgen, structures, advancements
```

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
