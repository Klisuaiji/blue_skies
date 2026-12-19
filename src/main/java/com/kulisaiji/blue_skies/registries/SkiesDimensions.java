package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.registries.core.DimensionRegistrar;
import com.kulisaiji.blue_skies.registries.core.RegistrarHolder;
import com.kulisaiji.blue_skies.world.DimensionAccessHelper;
import com.kulisaiji.blue_skies.world.SkiesSurfaceRuleData;
import com.kulisaiji.blue_skies.world.everbright.EverbrightChunkGenerator;
import com.kulisaiji.blue_skies.world.everdawn.EverdawnChunkGenerator;
import java.util.OptionalLong;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;

@RegistrarHolder
/** Registers the two Blue Skies dimension types together with their chunk generator settings. */
public class SkiesDimensions {
  public static final ResourceLocation EVERBRIGHT_ID = BlueSkies.locate("everbright");
  public static final ResourceLocation EVERDAWN_ID = BlueSkies.locate("everdawn");
  public static final DimensionRegistrar EVERBRIGHT = createEverbright();
  public static final DimensionRegistrar EVERDAWN = createEverdawn();

  private static DimensionRegistrar createEverbright() {
    Function<BootstrapContext<?>, DimensionType> dimType =
        c -> createDimensionType(OptionalLong.of(6000L), EVERBRIGHT_ID);
    Function<BootstrapContext<?>, NoiseGeneratorSettings> noiseSettings =
        c ->
            DimensionAccessHelper.newDimensionSettings(
                dummyNoise(),
                SkiesBlocks.turquoise_stone.defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                DimensionAccessHelper.noneNoiseRouter(),
                SkiesSurfaceRuleData.everbright(false, false, true),
                63,
                false);
    Function<BootstrapContext<?>, ChunkGenerator> chunkGen =
        c ->
            new EverbrightChunkGenerator(
                c.lookup(Registries.BIOME), c.lookup(Registries.NOISE_SETTINGS));
    return new DimensionRegistrar(EVERBRIGHT_ID, dimType, noiseSettings, chunkGen);
  }

  private static DimensionRegistrar createEverdawn() {
    Function<BootstrapContext<?>, DimensionType> dimType =
        c -> createDimensionType(OptionalLong.of(23200L), EVERDAWN_ID);
    Function<BootstrapContext<?>, NoiseGeneratorSettings> noiseSettings =
        c ->
            DimensionAccessHelper.newDimensionSettings(
                dummyNoise(),
                SkiesBlocks.lunar_stone.defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                DimensionAccessHelper.noneNoiseRouter(),
                SkiesSurfaceRuleData.everdawn(false, false, true),
                63,
                false);
    Function<BootstrapContext<?>, ChunkGenerator> chunkGen =
        c ->
            new EverdawnChunkGenerator(
                c.lookup(Registries.BIOME), c.lookup(Registries.NOISE_SETTINGS));
    return new DimensionRegistrar(EVERDAWN_ID, dimType, noiseSettings, chunkGen);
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

  private static NoiseSettings dummyNoise() {
    return NoiseSettings.create(0, 384, 1, 2);
  }

  public static ResourceKey<Level> everbrightKey() {
    return EVERBRIGHT.getLevelKey();
  }

  public static ResourceKey<Level> everdawnKey() {
    return EVERDAWN.getLevelKey();
  }

  public static boolean inSkyDimension(Entity entity) {
    return entity != null && inSkyDimension(entity.level().dimension());
  }

  public static boolean inSkyDimension(ResourceKey<Level> levelKey) {
    return levelKey.equals(everbrightKey()) || levelKey.equals(everdawnKey());
  }
}
