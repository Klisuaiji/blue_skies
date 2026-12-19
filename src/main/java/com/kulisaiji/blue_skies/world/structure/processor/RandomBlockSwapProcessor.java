package com.kulisaiji.blue_skies.world.structure.processor;

import com.kulisaiji.blue_skies.registries.SkiesStructureProcessors;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Replaces a configured block with another state with the given probability. */
public final class RandomBlockSwapProcessor extends StructureProcessor {
  public static final MapCodec<RandomBlockSwapProcessor> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BuiltInRegistries.BLOCK.byNameCodec()
                          .fieldOf("condition")
                          .forGetter(processor -> processor.condition),
                      Codec.FLOAT
                          .fieldOf("chance")
                          .forGetter(processor -> processor.chance),
                      BlockState.CODEC
                          .fieldOf("change_to")
                          .forGetter(processor -> processor.changeTo))
                  .apply(instance, RandomBlockSwapProcessor::new));

  private final Block condition;
  private final float chance;
  private final BlockState changeTo;

  /**
   * @param condition the block to replace
   * @param chance replacement probability in {@code [0, 1]}; {@code 0.1F} means 10%
   * @param changeTo the state to place
   */
  public RandomBlockSwapProcessor(Block condition, float chance, BlockState changeTo) {
    this.condition = condition;
    this.chance = chance;
    this.changeTo = changeTo;
  }

  /** Always replaces the condition block. */
  public RandomBlockSwapProcessor(Block condition, BlockState changeTo) {
    this(condition, 1.0F, changeTo);
  }

  public RandomBlockSwapProcessor(Block condition, float chance, Block changeTo) {
    this(condition, chance, changeTo.defaultBlockState());
  }

  /** Always replaces the condition block. */
  public RandomBlockSwapProcessor(Block condition, Block changeTo) {
    this(condition, changeTo.defaultBlockState());
  }

  @Nullable
  @Override
  public StructureTemplate.StructureBlockInfo processBlock(
      LevelReader level,
      BlockPos pos,
      BlockPos pos2,
      StructureTemplate.StructureBlockInfo existing,
      StructureTemplate.StructureBlockInfo placed,
      StructurePlaceSettings settings) {
    if (!placed.state().is(this.condition)) {
      return placed;
    }
    boolean replace =
        this.chance >= 1.0F || settings.getRandom(placed.pos()).nextFloat() < this.chance;
    return replace
        ? new StructureTemplate.StructureBlockInfo(placed.pos(), this.changeTo, null)
        : placed;
  }

  @Override
  protected StructureProcessorType<?> getType() {
    return SkiesStructureProcessors.SWAP_BLOCK;
  }
}
