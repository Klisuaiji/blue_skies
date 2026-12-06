/**
 * Networking.
 *
 * Payload definitions and handlers for the mod's custom packets.
 *
 * <p>Everything is built on the 1.21 payload API: a {@code CustomPacketPayload} record with a
 * {@code StreamCodec}, registered once through {@code PacketHandler}, and dispatched by direction.
 * There is no raw {@code SimpleChannel} left in the mod.
 */
package com.kulisaiji.blue_skies.network;
