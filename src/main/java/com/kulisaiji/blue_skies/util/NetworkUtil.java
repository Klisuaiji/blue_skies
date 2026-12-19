package com.kulisaiji.blue_skies.util;

import com.kulisaiji.blue_skies.BlueSkies;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Length-prefixed compressed NBT helpers for custom payloads.
 *
 * <p>Payloads are small sync packets, not user content, so the reader enforces a modest upper bound
 * to reject malformed packets before allocating a buffer.
 */
public final class NetworkUtil {
  private static final int MAX_PAYLOAD_BYTES = 16 * 1024 * 1024;

  private NetworkUtil() {}

  public static void writeCompressedNbt(FriendlyByteBuf buff, CompoundTag tag) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    byte[] bytes;
    try {
      NbtIo.writeCompressed(tag, out);
      bytes = out.toByteArray();
    } catch (IOException e) {
      BlueSkies.LOGGER.error("Failed to write NBT payload", e);
      bytes = new byte[0];
    }
    buff.writeVarInt(bytes.length);
    buff.writeBytes(bytes);
  }

  public static CompoundTag readCompressedNbt(FriendlyByteBuf buff) {
    int size = buff.readVarInt();
    if (size <= 0) {
      return new CompoundTag();
    }
    if (size > MAX_PAYLOAD_BYTES) {
      BlueSkies.LOGGER.error("Rejecting oversized NBT payload: {} bytes", size);
      return new CompoundTag();
    }

    byte[] bytes = new byte[size];
    buff.readBytes(bytes);
    try {
      return NbtIo.readCompressed(new ByteArrayInputStream(bytes), NbtAccounter.unlimitedHeap());
    } catch (IOException e) {
      BlueSkies.LOGGER.error("Failed to read NBT payload", e);
      return new CompoundTag();
    }
  }
}
