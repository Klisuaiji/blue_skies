package com.kulisaiji.blue_skies.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.kulisaiji.blue_skies.BlueSkies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Compressed NBT helpers for custom payloads.
 */
public final class NetworkUtil
{
	private NetworkUtil()
	{
	}

	public static void writeCompressedNbt(FriendlyByteBuf buff, CompoundTag tag)
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] bytes;
		try
		{
			NbtIo.writeCompressed(tag, out);
			bytes = out.toByteArray();
		}
		catch (IOException e)
		{
			BlueSkies.LOGGER.error("Failed to write NBT payload", e);
			bytes = new byte[0];
		}
		buff.writeVarInt(bytes.length);
		buff.writeBytes(bytes);
	}

	public static CompoundTag readCompressedNbt(FriendlyByteBuf buff)
	{
		int size = buff.readVarInt();
		if (size > 0)
		{
			byte[] bytes = new byte[size];
			buff.readBytes(bytes);
			try
			{
				return NbtIo.readCompressed(new ByteArrayInputStream(bytes), NbtAccounter.unlimitedHeap());
			}
			catch (IOException e)
			{
				BlueSkies.LOGGER.error("Failed to read NBT payload", e);
			}
		}
		return new CompoundTag();
	}
}
