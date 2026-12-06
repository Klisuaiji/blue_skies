/**
 * Blocks.
 *
 * All block classes, grouped by role.
 *
 * <ul>
 *   <li>{@code natural} - plants, mushrooms, vines, crystals and other world content</li>
 *   <li>{@code construction} - crafted building blocks, signs, pots, glass and machines</li>
 *   <li>{@code dungeon} - keystones, spikes and other dungeon-only blocks</li>
 *   <li>{@code misc} - one-off blocks such as portals, fires and trophies</li>
 *   <li>{@code util} - shared interfaces and helpers, no registry entries</li>
 * </ul>
 *
 * <p>Block classes never call {@code Registry.register} themselves; the instances are created and
 * registered from {@code registries.SkiesBlocks}.
 */
package com.kulisaiji.blue_skies.blocks;
