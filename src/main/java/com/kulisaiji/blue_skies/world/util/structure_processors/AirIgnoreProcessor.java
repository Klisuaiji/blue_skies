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
 * Makes {@code minecraft:structure_void} in a structure template transparent so that existing
 * terrain is preserved, while template air still carves out room interiors (replicating the
 * original gel removal processor's behaviour without requiring the gel block). Used by pools that
 * place {@code blue_skies:data_pool_element}.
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
    return placed.state().is(Blocks.STRUCTURE_VOID) ? null : placed;
  }

  @Override
  protected StructureProcessorType<?> getType() {
    return SkiesStructureProcessors.AIR_IGNORE;
  }
}
