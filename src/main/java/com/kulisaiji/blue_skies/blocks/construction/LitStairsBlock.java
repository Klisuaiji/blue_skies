package com.kulisaiji.blue_skies.blocks.construction;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

/** Lit Stairs block. */
public class LitStairsBlock extends StairBlock {
  public static final MapCodec<LitStairsBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockState.CODEC
                          .fieldOf("base_state")
                          .forGetter(LitStairsBlock::getBaseState),
                      propertiesCodec())
                  .apply(instance, LitStairsBlock::new));

  private final BlockState baseState;

  public LitStairsBlock(Supplier<BlockState> state, Properties properties) {
    this(state.get(), properties);
  }

  public LitStairsBlock(BlockState state, Properties properties) {
    super(state, properties);
    this.baseState = state;
  }

  public BlockState getBaseState() {
    return this.baseState;
  }

  public MapCodec<? extends LitStairsBlock> codec() {
    return CODEC;
  }

  public boolean useShapeForLightOcclusion(BlockState state) {
    return false;
  }
}
