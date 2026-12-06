# Contributing to Blue Skies: Redux

First of all, thank you for looking at the code. This repository is a decompilation-based
continuation of Blue Skies on Minecraft 1.21.1 / NeoForge, so the single most valuable
contribution is **finding and fixing places where the port does not behave like the
original mod**.

Before anything else, read [LICENSE](LICENSE). The repository is **All Rights Reserved**.
By opening a pull request you accept that your contribution is published under the same
terms and that it may not be used commercially.

## What we accept

| Kind of change | Accepted? |
| --- | --- |
| Fixing a broken registration, mixin, entity behaviour, block or item | Yes |
| Correcting data: recipes, loot tables, tags, models, language keys | Yes |
| Removing decompiler leftovers, dead code, duplicated logic | Yes |
| Rewriting confusing code so it can be re-developed | Yes, if behaviour is unchanged |
| Documentation: javadoc, package docs, README | Yes |
| New gameplay content that is not in the original mod | Discuss in an issue first |
| Reformatting the whole repository in an unrelated PR | No — keep diffs reviewable |

## Getting set up

Requirements: **JDK 21** (the toolchain is pinned in `build.gradle`) and a network
connection for the first build, which downloads NeoForge, Minecraft and the decompiled
sources.

```bash
./gradlew build          # compile + process resources + assemble the jar
./gradlew runClient      # launch a development client
./gradlew runServer      # launch a headless development server (accept run/eula.txt)
./gradlew runData        # regenerate src/generated/resources
```

The build output is `build/libs/blue_skies_redux-<version>.jar`.

If a build fails while resolving `maven.neoforged.net`, put the official CDN mirror
first in `settings.gradle` / `build.gradle`; nothing in the repository depends on a
specific mirror.

## Conventions

- **Java**: Java 21, two space indentation, 100 column soft limit, LF line endings
  (enforced by `.gitattributes` and `.editorconfig`).
- **Naming**: Minecraft names win. Use the official Mojang names for classes, methods
  and parameters (`Level`, `BlockPos`, `ItemStack`, `getBlockState()`), never the old
  MCP/SRG names.
- **Comments**: explain intent and constraints, not the obvious. A class javadoc should
  say what the class is responsible for; a method comment should explain a non-obvious
  decision, an API quirk or why a workaround exists. `// increment i` is noise.
- **Logging**: use `BlueSkies.LOGGER` (or `BlueSkies.makeLogger(Class)`), never
  `System.out`. Exceptions must be logged with the exception object, not just a message.
- **Registries**: ids are always `blue_skies:<name>`; a new content class needs an entry
  in the matching `Skies*` registry, an `en_us.json` key, a model/blockstate if it is a
  block or item, and a loot table if it is a block.
- **Client code**: anything that touches `net.minecraft.client.*` belongs in
  `com.kulisaiji.blue_skies.client` and must be reached only from the client side
  (`@OnlyIn(Dist.CLIENT)`, `level.isClientSide()`, or a client event handler).
- **Mixins**: a mixin is a last resort. If the same result can be reached through a
  NeoForge event, a capability, an access transformer or a data-driven hook, do that
  instead. A new mixin must state its target, why the target is needed and what happens
  if the injection fails.

## Commits and pull requests

- Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/):
  `fix:`, `feat:`, `refactor:`, `docs:`, `build:`, `ci:`, `chore:`.
- One logical change per commit; a porting fix and a repository-wide reformat do not
  belong in the same commit.
- Fill in the pull request template, especially the "How was this tested?" section —
  "compiles" is not the same as "works".
- Before pushing, make sure `./gradlew build` passes and that a development server
  starts without new errors in `logs/latest.log`.

## Reporting problems

Use the issue templates:

- **Bug report** — something in game does not work.
- **Feature request** — missing content or a quality-of-life change.
- **Question** — build, installation or usage help.

Please attach `logs/latest.log` and, when available, `crash-reports/`. A crash report
almost always names the exact registration or mixin that failed.

## Legal

- Do not commit decompiled Minecraft code, Mojang assets, or anything that is not
  already part of this repository.
- Do not add dependencies that forbid redistribution; the port targets a self-contained
  jar.
- The original Blue Skies assets remain the property of Modding Legacy and their
  respective rights holders.
