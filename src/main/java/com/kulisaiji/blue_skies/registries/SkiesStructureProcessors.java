package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.world.util.structure_processors.AirIgnoreProcessor;
import com.kulisaiji.blue_skies.world.util.structure_processors.RemoveSnowStructureProcessor;
import com.kulisaiji.blue_skies.world.util.structure_processors.VinesProcessor;
import com.kulisaiji.blue_skies.world.structure.processor.RandomBlockSwapProcessor;
import com.kulisaiji.blue_skies.world.structure.processor.RemoveFillerProcessor;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

/**
 * Structure processor types registered by the mod.
 *
 * <p>Processors are referenced by name from the structure JSON, so the ids here are part of the
 * data pack contract and must not change without a migration.
 */
public class SkiesStructureProcessors {
  @Deprecated
  public static final StructureProcessorType<RemoveFillerProcessor> REMOVE_FILLER =
      register("remove_filler", RemoveFillerProcessor.CODEC);

  public static final StructureProcessorType<RandomBlockSwapProcessor> SWAP_BLOCK =
      register("random_block_swap", RandomBlockSwapProcessor.CODEC);
  public static final StructureProcessorType<RemoveSnowStructureProcessor> REMOVE_SNOW =
      register("remove_snow", RemoveSnowStructureProcessor.CODEC);
  public static final StructureProcessorType<VinesProcessor> VINES =
      register("vines", VinesProcessor.CODEC);
  public static final StructureProcessorType<AirIgnoreProcessor> AIR_IGNORE =
      register("air_ignore", AirIgnoreProcessor.CODEC);

  public static void init() {}

  static <P extends StructureProcessor> StructureProcessorType<P> register(
      String key, MapCodec<P> codec) {
    return (StructureProcessorType<P>)
        Registry.register(
            BuiltInRegistries.STRUCTURE_PROCESSOR,
            BlueSkies.locate(key),
            (StructureProcessorType<P>) () -> codec);
  }
}
