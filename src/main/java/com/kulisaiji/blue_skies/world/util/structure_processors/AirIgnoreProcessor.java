package com.kulisaiji.blue_skies.world.util.structure_processors;

import com.kulisaiji.blue_skies.registries.SkiesStructureProcessors;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Makes air in a structure template transparent: template air never overwrites whatever block is
 * already in the world at that position. The old gel pool element did the same through
 * {@code RemoveGelStructureProcessor}; this vanilla-style processor keeps that behaviour for the
 * pools that use {@code blue_skies:data_pool_element}.
 */
public class AirIgnoreProcessor extends StructureProcessor {
  public static final AirIgnoreProcessor INSTANCE = new AirIgnoreProcessor();
  public static final MapCodec<AirIgnoreProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

  @Nullable
  @Override
  public StructureBlockInfo processBlock(
      LevelReader level,
      BlockPos offset,
      BlockPos pos,
      StructureBlockInfo raw,
      StructureBlockInfo placed,
      StructurePlaceSettings settings) {
    return placed.state().is(Blocks.AIR) ? null : placed;
  }

  @Override
  protected StructureProcessorType<?> getType() {
    return SkiesStructureProcessors.AIR_IGNORE;
  }
}
