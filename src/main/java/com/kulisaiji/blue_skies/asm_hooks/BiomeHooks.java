package com.kulisaiji.blue_skies.asm_hooks;

import com.kulisaiji.blue_skies.lib.gel.api.structure.StructureAccessHelper;
import com.kulisaiji.blue_skies.registries.SkiesStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Small static hooks invoked from mixins / access transformers that have to run inside Minecraft.
 *
 * <p>Keeping them in a dedicated, dependency-light class means the mixin itself only has to perform
 * a single static call instead of reproducing world generation logic inside bytecode.
 */
public final class BiomeHooks {

  private BiomeHooks() {}

  /**
   * Prevents snow from forming on top of the Nature Dungeon while chunks are being generated.
   *
   * <p>The dungeon is generated above {@code y=145}; without this check snow layers are placed over
   * the structure shell as soon as the chunk is populated, which visually breaks the build.
   *
   * @param biome the biome being decorated
   * @param reader the level view the generation step is working in
   * @param pos the position that is about to receive a snow layer
   * @return {@code true} if snow must be suppressed at {@code pos}
   */
  public static boolean preventSnow(Biome biome, LevelReader reader, BlockPos pos) {
    if (!biome.coldEnoughToSnow(pos) || !(reader instanceof WorldGenLevel levelGen)) {
      return false;
    }

    if (pos.getY() <= 145) {
      return false;
    }

    Structure structure = SkiesStructures.NATURE_DUNGEON.getStructure().get(levelGen);
    return structure != null && StructureAccessHelper.isInStructure(levelGen, structure, pos);
  }
}
