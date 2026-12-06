/**
 * Blue Skies: Redux.
 *
 * Root package of Blue Skies: Redux.
 *
 * <p>Holds the mod entry point ({@link com.kulisaiji.blue_skies.BlueSkies}), the configuration, and
 * the few classes that have to stay reachable from every other package: the scheduler that drives
 * the mod's delayed tasks, the supporter list loader, and the shared constants.
 *
 * <p>The mod is split into packages by responsibility rather than by Minecraft class:
 *
 * <ul>
 *   <li>{@code registries} - every registry object the mod owns, one class per registry</li>
 *   <li>{@code blocks}, {@code items}, {@code entities} - content classes</li>
 *   <li>{@code world} - dimensions, biomes, features, structures</li>
 *   <li>{@code client} - rendering, models, screens, particles</li>
 *   <li>{@code network} - payload definitions and their handlers</li>
 *   <li>{@code data} - codec-backed data files and their managers</li>
 *   <li>{@code asm_hooks} - plain static helpers that mixins call into</li>
 *   <li>{@code mixin} - the mixins themselves, which should stay as thin as possible</li>
 *   <li>{@code lib.gel} - the embedded Structure Gel API</li>
 * </ul>
 */
package com.kulisaiji.blue_skies;
