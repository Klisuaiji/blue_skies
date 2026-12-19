package com.kulisaiji.blue_skies.world;

import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;

/** Helpers for building {@link NoiseGeneratorSettings} for the sky dimensions. */
public final class DimensionAccessHelper extends NoiseRouterData {
  private DimensionAccessHelper() {}

  /** Exposes {@link NoiseRouterData#none()} without reflective member lookup. */
  public static NoiseRouter noneNoiseRouter() {
    return none();
  }

  /** Creates noise generator settings for a sky dimension with no spawn targets or ore veins. */
  public static NoiseGeneratorSettings newDimensionSettings(
      NoiseSettings noise,
      BlockState defaultBlock,
      BlockState defaultFluid,
      NoiseRouter noiseRouter,
      SurfaceRules.RuleSource surfaceRule,
      int seaLevel,
      boolean useLegacyRandomSource) {
    return new NoiseGeneratorSettings(
        noise,
        defaultBlock,
        defaultFluid,
        noiseRouter,
        surfaceRule,
        List.of(),
        seaLevel,
        false,
        false,
        false,
        useLegacyRandomSource);
  }
}
