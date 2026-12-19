package com.kulisaiji.blue_skies.world.structure.processor;

import com.kulisaiji.blue_skies.registries.SkiesStructureProcessors;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Removes template air blocks so they act like structure void instead of clearing terrain. */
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
    return placed.state().isAir() ? null : placed;
  }

  @Override
  protected StructureProcessorType<?> getType() {
    return SkiesStructureProcessors.REMOVE_FILLER;
  }
}
