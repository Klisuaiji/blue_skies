# Pull request

## What does this change?

<!-- One or two sentences: what was broken or missing, and what this PR does about it. -->

## Why?

<!-- The motivation. Link the issue this closes, e.g. "Closes #12". -->

## Type of change

- [ ] Bug fix (behaviour now matches the original Blue Skies / the 1.21.1 API)
- [ ] Porting fix (1.20.4 code adapted to a NeoForge 1.21.1 API)
- [ ] Cleanup only (no behavioural change: dead code, formatting, naming)
- [ ] Documentation
- [ ] Build / CI / repository infrastructure

## Which parts of the mod does it touch?

<!-- e.g. registries, worldgen (Everbright), entity AI, GUI, datapack JSON -->

## How was this tested?

- [ ] `./gradlew build` succeeds locally
- [ ] `./gradlew runClient` starts and the affected content was exercised in game
- [ ] `./gradlew runServer` starts without errors in `logs/latest.log`
- [ ] Data generation (`./gradlew runData`) produces no unexpected diff
- [ ] Not testable in game (documentation / CI only)

Details:

<!-- Paste relevant log lines, or describe the in-game steps and what you observed. -->

## Checklist

- [ ] The change is limited to what the description says; no unrelated reformatting.
- [ ] New or changed public classes/methods have javadoc explaining *why*, not just *what*.
- [ ] No new `System.out` / `printStackTrace()` calls; use the mod logger.
- [ ] No new mixins unless unavoidable, and any new mixin declares its target and reason.
- [ ] Resource files (models, blockstates, lang keys, tags, loot tables) match the code changes.
- [ ] I have read `CONTRIBUTING.md` and agree that contributions fall under the repository's
      All Rights Reserved notice.
