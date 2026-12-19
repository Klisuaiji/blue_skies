package com.kulisaiji.blue_skies.world.structure;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** Hook that may replace or drop blocks after template processors have run. */
@FunctionalInterface
public interface ModifyState {
  ModifyState NOOP = (level, rand, pos, originalState) -> originalState;

  /**
   * Modifies the passed state.
   *
   * @return The new block state to place, or {@code null} to prevent placement.
   */
  @Nullable
  BlockState modifyState(
      ServerLevelAccessor level, RandomSource rand, BlockPos pos, BlockState originalState);
}
