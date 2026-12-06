/**
 * Mod compatibility.
 *
 * Optional integrations with other mods.
 *
 * <p>Each class is guarded: it is only loaded when the target mod is present, so a missing mod never
 * produces a {@code NoClassDefFoundError}. Compatibility code must never be a hard dependency of the
 * core content.
 */
package com.kulisaiji.blue_skies.compat;
