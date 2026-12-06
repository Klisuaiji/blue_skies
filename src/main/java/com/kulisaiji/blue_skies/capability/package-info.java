/**
 * Data attachments.
 *
 * The mod's per-player and per-entity data, implemented with NeoForge data attachments instead of
 * the removed capability system.
 *
 * <p>{@code SkiesPlayer} wraps the attached data and exposes the accessors used across the mod; the
 * serializer next to it defines the saved form. Anything that has to survive a death or a dimension
 * change is marked {@code copyOnDeath} on the attachment type.
 */
package com.kulisaiji.blue_skies.capability;
