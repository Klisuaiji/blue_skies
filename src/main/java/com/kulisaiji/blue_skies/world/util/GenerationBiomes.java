package com.kulisaiji.blue_skies.world.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

/**
 * Biome lookups that are safe to run inside world generation.
 *
 * <p>{@link LevelReader#getBiome(BlockPos)} goes through the biome manager and ends up in {@code
 * WorldGenRegion.getChunk}, which throws {@code IllegalStateException: Requested chunk unavailable
 * during world generation} as soon as the queried position falls outside the chunks cached for the
 * current generation step - for example a 16 block wide feature footprint that spills over the
 * region border. A single throw there kills the whole chunk task, which on an integrated server
 * disconnects the player.
 *
 * <p>The uncached noise lookup asks the dimension's biome source directly and never touches chunk
 * storage.
 */
public final class GenerationBiomes {
  private GenerationBiomes() {}

  public static Holder<Biome> holderAt(LevelReader level, BlockPos pos) {
    return level.getUncachedNoiseBiome(
        QuartPos.fromBlock(pos.getX()),
        QuartPos.fromBlock(pos.getY()),
        QuartPos.fromBlock(pos.getZ()));
  }

  public static Biome at(LevelReader level, BlockPos pos) {
    return holderAt(level, pos).value();
  }
}
