package com.kulisaiji.blue_skies.blocks.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** Geometry of one candidate portal frame found by {@link SkyPortalFinder}. */
public final class SkyPortalShape {
  private final Direction.Axis axis;
  private final Direction rightDir;
  private final int numPortalBlocks;
  private final BlockPos bottomLeft;
  private final int height;
  private final int width;
  private final SkyPortalBlock portal;

  SkyPortalShape(
      Direction.Axis axis,
      int numPortalBlocks,
      Direction rightDir,
      BlockPos bottomLeft,
      int width,
      int height,
      SkyPortalBlock portal) {
    this.axis = axis;
    this.numPortalBlocks = numPortalBlocks;
    this.rightDir = rightDir;
    this.bottomLeft = bottomLeft;
    this.width = width;
    this.height = height;
    this.portal = portal;
  }

  public int numberOfPortalBlocks() {
    return this.numPortalBlocks;
  }

  public boolean isValid() {
    return this.width >= SkyPortalFinder.MIN_WIDTH
        && this.width <= SkyPortalFinder.MAX_WIDTH
        && this.height >= SkyPortalFinder.MIN_HEIGHT
        && this.height <= SkyPortalFinder.MAX_HEIGHT;
  }

  public void createPortalBlocks(LevelAccessor level) {
    BlockState state = this.portal.defaultBlockState().setValue(SkyPortalBlock.AXIS, this.axis);
    BlockPos.betweenClosed(
            this.bottomLeft,
            this.bottomLeft
                .relative(Direction.UP, this.height - 1)
                .relative(this.rightDir, this.width - 1))
        .forEach(pos -> level.setBlock(pos, state, 18));
  }

  public boolean isComplete() {
    return this.isValid() && this.numPortalBlocks == this.width * this.height;
  }
}
