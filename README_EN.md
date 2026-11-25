> **Important legal notice:** This is an unofficial porting and technical adaptation project for Blue Skies targeting Minecraft 1.21.1 / NeoForge. It is not an official Modding Legacy project and does not imply endorsement by the original developers. All upstream Blue Skies code, assets, and related intellectual property remain the property of Modding Legacy and their respective rights holders. This repository does not claim ownership of upstream materials. See [LICENSE](LICENSE).

# Blue Skies — Minecraft 1.21.1 NeoForge

[中文说明](README.md)

Blue Skies is an exploration-focused Minecraft content mod that introduces two contrasting dimensions: **Everbright** and **Everdawn**. Each dimension features its own biomes, resources, creatures, structures, and exploration content.

This project adapts the upstream Blue Skies project for Minecraft 1.21.1 / NeoForge. Its goals are to improve the experience on the newer game version, address porting issues, and establish a foundation for further refinement.

> This is an unofficial project. The original Blue Skies mod is developed by [Modding Legacy](https://gitlab.com/modding-legacy/blue-skies). This repository is independently maintained and is not affiliated with the original team.

## Features

- **Two dimensions**
  - **Everbright** — A world defined by an atmosphere of perpetual daylight.
  - **Everdawn** — A contrasting world under an atmosphere of eternal dusk.
- **Dimension-specific content**
  - Unique biomes, blocks, items, and resources.
  - Dimension-specific creatures, locations, and structures.
  - Dungeons, bosses, and progression-oriented exploration.
- **World generation**
  - Dimension terrain and biome generation.
  - Structure placement and related generation settings.
  - Ongoing validation of terrain, structure generation, and behavior across environments.
- **Gameplay systems**
  - Dimension exploration and progression.
  - Dedicated equipment, materials, and crafting content.
  - Version adaptation and fixes for existing mechanics.

These features describe the upstream Blue Skies design. The completeness of each feature in this port may vary; refer to the current development state and in-game testing.

## Compatibility

| Component | Target |
| --- | --- |
| Minecraft | 1.21.1 |
| Mod Loader | NeoForge |
| NeoForge | 21.1.234+ |
| Java | 21 |

The initial priority is reliable operation on the target Minecraft and loader versions. Compatibility with third-party dimension, biome, and world-generation mods is subject to individual testing and is not guaranteed unless explicitly verified.

## Included Components

This repository includes the relevant **Structure Gel** API source code required by Blue Skies for structure and world-generation functionality.

- [Structure Gel — GitHub](https://github.com/Klisuaiji/structure_gel)

Structure Gel is included as source code in this project; users do not need to install it as a separate dependency. Rights to the included code and the original project remain with their respective owners.

## Development Status

This project is still undergoing porting and refinement. Current and future priorities include:

- Completing Minecraft 1.21.1 / NeoForge API adaptation.
- Auditing dimension registration, terrain generation, and biome generation.
- Validating structure, dungeon, and related generation workflows.
- Checking the behavior of entities, items, blocks, and progression systems.
- Improving gameplay and expanding content where appropriate.
- Gradually testing compatibility with commonly used world-generation and biome mods.

Implementation status may change during development. Refer to the current source code, commit history, and Issues for the latest information.

## Credits

- **Modding Legacy** — Original Blue Skies mod and development team.
- **Structure Gel** — Structure and world-generation infrastructure used by the upstream project.
- **Kulisaiji** — Porting, adaptation, and maintenance of this repository.

Upstream project:

- [Blue Skies — Modding Legacy](https://gitlab.com/modding-legacy/blue-skies)

## Copyright & Licensing

All original Blue Skies code, textures, models, sounds, and other upstream assets remain the property of Modding Legacy and their respective rights holders. Porting and adaptation do not change ownership of upstream materials.

This repository does not grant permission to redistribute, modify, or commercially exploit third-party upstream code or assets. Any use, redistribution, or derivative development involving upstream materials must comply with the applicable permissions and license terms.

The license and usage restrictions applicable to this repository are defined in [LICENSE](LICENSE). Do not assume that this repository or its contents are authorized for commercial use or unrestricted redistribution without explicit permission.
