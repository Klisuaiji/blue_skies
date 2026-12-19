package com.kulisaiji.blue_skies.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Places a structure template with a per-placement {@link ModifyState} override. */
public final class TemplatePlacer {
  private TemplatePlacer() {}

  public static boolean placeInWorld(
      StructureTemplate template,
      ServerLevelAccessor level,
      BlockPos pos1,
      BlockPos pos2,
      StructurePlaceSettings placeSettings,
      RandomSource rand,
      int placeFlags,
      ModifyState stateModifier) {
    ((StructureSettingsData) placeSettings).skies$setStateModifier(stateModifier);
    return template.placeInWorld(level, pos1, pos2, placeSettings, rand, placeFlags);
  }
}
