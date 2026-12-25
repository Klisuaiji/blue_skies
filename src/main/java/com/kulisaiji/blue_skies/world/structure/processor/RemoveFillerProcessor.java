package com.kulisaiji.blue_skies.world.structure.processor;

import com.kulisaiji.blue_skies.registries.SkiesStructureProcessors;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Skips {@code minecraft:structure_void} entries during template placement while letting template
 * air clear the interior of rooms. This is the gel-free equivalent of the original
 * {@code RemoveGelStructureProcessor}: gel was replaced by air to carve rooms, and air was treated
 * as structure void. After gel was stripped from the templates, the original air entries were
 * converted to {@code minecraft:structure_void} so the two meanings stay distinct.
 */
public final class RemoveFillerProcessor extends StructureProcessor {
  public static final RemoveFillerProcessor INSTANCE = new RemoveFillerProcessor();
  public static final MapCodec<RemoveFillerProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

  private RemoveFillerProcessor() {}

  @Nullable
  @Override
  public StructureTemplate.StructureBlockInfo processBlock(
      LevelReader level,
      BlockPos pos,
      BlockPos pos2,
      StructureTemplate.StructureBlockInfo existing,
      StructureTemplate.StructureBlockInfo placed,
      StructurePlaceSettings settings) {
    return placed.state().is(Blocks.STRUCTURE_VOID) ? null : placed;
  }

  @Override
  protected StructureProcessorType<?> getType() {
    return SkiesStructureProcessors.REMOVE_FILLER;
  }
}
