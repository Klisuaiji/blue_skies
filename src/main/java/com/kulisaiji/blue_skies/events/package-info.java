/**
 * Gameplay event handlers.
 *
 * Forge/NeoForge event subscribers that implement gameplay rules: progression gates, dimension
 * entry, loot modification, spawn control and the per-tick housekeeping of the mod's world data.
 *
 * <p>Handlers here are registered on the game bus. Anything that has to run before the registries
 * freeze belongs in {@code registries.SkiesRegistry} instead.
 */
package com.kulisaiji.blue_skies.events;
