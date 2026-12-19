package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.world.DimensionAccessHelper;
import com.kulisaiji.blue_skies.world.SkiesSurfaceRuleData;
import com.kulisaiji.blue_skies.world.everbright.EverbrightChunkGenerator;
import com.kulisaiji.blue_skies.world.everdawn.EverdawnChunkGenerator;
import java.util.OptionalLong;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;

/** Registry keys and datagen bootstraps for the two Blue Skies dimensions. */
public final class SkiesDimensions {
  public static final ResourceLocation EVERBRIGHT_ID = BlueSkies.locate("everbright");
  public static final ResourceLocation EVERDAWN_ID = BlueSkies.locate("everdawn");
  public static final ResourceKey<DimensionType> EVERBRIGHT_TYPE =
      ResourceKey.create(Registries.DIMENSION_TYPE, EVERBRIGHT_ID);
  public static final ResourceKey<DimensionType> EVERDAWN_TYPE =
      ResourceKey.create(Registries.DIMENSION_TYPE, EVERDAWN_ID);
  public static final ResourceKey<NoiseGeneratorSettings> EVERBRIGHT_NOISE_SETTINGS =
      ResourceKey.create(Registries.NOISE_SETTINGS, EVERBRIGHT_ID);
  public static final ResourceKey<NoiseGeneratorSettings> EVERDAWN_NOISE_SETTINGS =
      ResourceKey.create(Registries.NOISE_SETTINGS, EVERDAWN_ID);
  public static final ResourceKey<LevelStem> EVERBRIGHT_STEM =
      ResourceKey.create(Registries.LEVEL_STEM, EVERBRIGHT_ID);
  public static final ResourceKey<LevelStem> EVERDAWN_STEM =
      ResourceKey.create(Registries.LEVEL_STEM, EVERDAWN_ID);
  public static final ResourceKey<Level> EVERBRIGHT_LEVEL =
      ResourceKey.create(Registries.DIMENSION, EVERBRIGHT_ID);
  public static final ResourceKey<Level> EVERDAWN_LEVEL =
      ResourceKey.create(Registries.DIMENSION, EVERDAWN_ID);

  private static final NoiseSettings SKY_NOISE = NoiseSettings.create(0, 384, 1, 2);

  private SkiesDimensions() {}

  public static void bootstrapDimensionTypes(BootstrapContext<DimensionType> context) {
    context.register(EVERBRIGHT_TYPE, createDimensionType(OptionalLong.of(6000L), EVERBRIGHT_ID));
    context.register(EVERDAWN_TYPE, createDimensionType(OptionalLong.of(23200L), EVERDAWN_ID));
  }

  public static void bootstrapNoiseSettings(BootstrapContext<NoiseGeneratorSettings> context) {
    context.register(
        EVERBRIGHT_NOISE_SETTINGS,
        DimensionAccessHelper.newDimensionSettings(
            SKY_NOISE,
            SkiesBlocks.turquoise_stone.defaultBlockState(),
            Blocks.WATER.defaultBlockState(),
            DimensionAccessHelper.noneNoiseRouter(),
            SkiesSurfaceRuleData.everbright(false, false, true),
            63,
            false));
    context.register(
        EVERDAWN_NOISE_SETTINGS,
        DimensionAccessHelper.newDimensionSettings(
            SKY_NOISE,
            SkiesBlocks.lunar_stone.defaultBlockState(),
            Blocks.WATER.defaultBlockState(),
            DimensionAccessHelper.noneNoiseRouter(),
            SkiesSurfaceRuleData.everdawn(false, false, true),
            63,
            false));
  }

  public static void bootstrapLevelStems(BootstrapContext<LevelStem> context) {
    var dimTypes = context.lookup(Registries.DIMENSION_TYPE);
    context.register(
        EVERBRIGHT_STEM,
        new LevelStem(
            dimTypes.getOrThrow(EVERBRIGHT_TYPE),
            new EverbrightChunkGenerator(
                context.lookup(Registries.BIOME), context.lookup(Registries.NOISE_SETTINGS))));
    context.register(
        EVERDAWN_STEM,
        new LevelStem(
            dimTypes.getOrThrow(EVERDAWN_TYPE),
            new EverdawnChunkGenerator(
                context.lookup(Registries.BIOME), context.lookup(Registries.NOISE_SETTINGS))));
  }

  /** Builds a sky dimension type with the mod's historical defaults. */
  private static DimensionType createDimensionType(OptionalLong fixedTime, ResourceLocation effects) {
    return new DimensionType(
        fixedTime,
        true,
        false,
        false,
        true,
        1.0,
        true,
        false,
        0,
        384,
        384,
        BlockTags.INFINIBURN_OVERWORLD,
        effects,
        0.0F,
        new DimensionType.MonsterSettings(false, true, UniformInt.of(0, 7), 0));
  }

  public static ResourceKey<Level> everbrightKey() {
    return EVERBRIGHT_LEVEL;
  }

  public static ResourceKey<Level> everdawnKey() {
    return EVERDAWN_LEVEL;
  }

  public static boolean inSkyDimension(Entity entity) {
    return entity != null && inSkyDimension(entity.level().dimension());
  }

  public static boolean inSkyDimension(ResourceKey<Level> levelKey) {
    return levelKey.equals(everbrightKey()) || levelKey.equals(everdawnKey());
  }
}
