package com.kulisaiji.blue_skies.blocks.portal;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Scans the block grid around a candidate position to find a rectangular portal frame.
 *
 * <p>The frame and interior predicates come from {@link SkyPortalBlock}, so the same scanner works
 * for both dimensions while keeping the block interactions polymorphic.
 */
public final class SkyPortalFinder {
  public static final int MIN_WIDTH = 2;
  public static final int MAX_WIDTH = 21;
  public static final int MIN_HEIGHT = 3;
  public static final int MAX_HEIGHT = 21;

  private final SkyPortalBlock portal;
  private final BlockBehaviour.StatePredicate isFrame;
  private final BlockBehaviour.StatePredicate canReplace;

  public SkyPortalFinder(SkyPortalBlock portal) {
    this(portal, portal::isFrame, portal::canReplace);
  }

  public SkyPortalFinder(
      SkyPortalBlock portal,
      BlockBehaviour.StatePredicate isFrame,
      BlockBehaviour.StatePredicate canReplace) {
    this.portal = portal;
    this.isFrame = isFrame;
    this.canReplace = canReplace;
  }

  public SkyPortalBlock portal() {
    return this.portal;
  }

  public Optional<SkyPortalShape> findEmptyPortalShape(
      LevelAccessor level, BlockPos bottomLeft, Direction.Axis axis) {
    return this.findPortalShape(
        level, bottomLeft, shape -> shape.isValid() && shape.numberOfPortalBlocks() == 0, axis);
  }

  public Optional<SkyPortalShape> findPortalShape(
      LevelAccessor level,
      BlockPos bottomLeft,
      Predicate<SkyPortalShape> predicate,
      Direction.Axis axis) {
    Optional<SkyPortalShape> shape =
        Optional.of(this.findAnyShape(level, bottomLeft, axis)).filter(predicate);
    if (shape.isPresent()) {
      return shape;
    }

    Direction.Axis otherAxis = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
    return Optional.of(this.findAnyShape(level, bottomLeft, otherAxis)).filter(predicate);
  }

  public SkyPortalShape findAnyShape(BlockGetter level, BlockPos pos, Direction.Axis axis) {
    Direction direction = axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
    BlockPos bottomLeft = this.calculateBottomLeft(level, direction, pos);
    if (bottomLeft == null) {
      return new SkyPortalShape(axis, 0, direction, pos, 0, 0, this.portal);
    }

    int width = this.calculateWidth(level, bottomLeft, direction);
    if (width == 0) {
      return new SkyPortalShape(axis, 0, direction, bottomLeft, 0, 0, this.portal);
    }

    MutableInt portalCount = new MutableInt();
    int height = this.calculateHeight(level, bottomLeft, direction, width, portalCount);
    return new SkyPortalShape(
        axis, portalCount.getValue(), direction, bottomLeft, width, height, this.portal);
  }

  @Nullable
  private BlockPos calculateBottomLeft(BlockGetter level, Direction dir, BlockPos pos) {
    int minY = Math.max(level.getMinBuildHeight(), pos.getY() - MAX_HEIGHT);

    while (pos.getY() > minY && this.canReplace(level, pos.below())) {
      pos = pos.below();
    }

    Direction direction = dir.getOpposite();
    int distance = this.getDistanceUntilEdgeAboveFrame(level, pos, direction) - 1;
    return distance < 0 ? null : pos.relative(direction, distance);
  }

  private int calculateWidth(BlockGetter level, BlockPos pos, Direction dir) {
    int width = this.getDistanceUntilEdgeAboveFrame(level, pos, dir);
    return width >= MIN_WIDTH && width <= MAX_WIDTH ? width : 0;
  }

  private int getDistanceUntilEdgeAboveFrame(BlockGetter level, BlockPos pos, Direction dir) {
    BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

    for (int i = 0; i <= MAX_WIDTH; i++) {
      mutablePos.set(pos).move(dir, i);
      BlockState state = level.getBlockState(mutablePos);
      if (!this.canReplace(level, mutablePos)) {
        if (this.isFrame.test(state, level, mutablePos)) {
          return i;
        }
        break;
      }

      BlockState belowState = level.getBlockState(mutablePos.move(Direction.DOWN));
      if (!this.isFrame.test(belowState, level, mutablePos)) {
        break;
      }
    }

    return 0;
  }

  private int calculateHeight(
      BlockGetter level, BlockPos pos, Direction dir, int width, MutableInt portalCount) {
    BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
    int height = this.getDistanceUntilTop(level, pos, dir, mutablePos, width, portalCount);
    return height >= MIN_HEIGHT
            && height <= MAX_HEIGHT
            && this.hasTopFrame(level, pos, dir, mutablePos, width, height)
        ? height
        : 0;
  }

  private boolean hasTopFrame(
      BlockGetter level,
      BlockPos pos,
      Direction dir,
      BlockPos.MutableBlockPos mutPos,
      int width,
      int height) {
    for (int i = 0; i < width; i++) {
      BlockPos.MutableBlockPos mutablePos =
          mutPos.set(pos).move(Direction.UP, height).move(dir, i);
      if (!this.isFrame.test(level.getBlockState(mutablePos), level, mutablePos)) {
        return false;
      }
    }

    return true;
  }

  private int getDistanceUntilTop(
      BlockGetter level,
      BlockPos pos,
      Direction dir,
      BlockPos.MutableBlockPos mutPos,
      int width,
      MutableInt portalCount) {
    for (int i = 0; i < MAX_HEIGHT; i++) {
      mutPos.set(pos).move(Direction.UP, i).move(dir, -1);
      if (!this.isFrame.test(level.getBlockState(mutPos), level, mutPos)) {
        return i;
      }

      mutPos.set(pos).move(Direction.UP, i).move(dir, width);
      if (!this.isFrame.test(level.getBlockState(mutPos), level, mutPos)) {
        return i;
      }

      for (int j = 0; j < width; j++) {
        mutPos.set(pos).move(Direction.UP, i).move(dir, j);
        BlockState state = level.getBlockState(mutPos);
        if (!this.canReplace(level, mutPos)) {
          return i;
        }

        if (state.is(this.portal)) {
          portalCount.increment();
        }
      }
    }

    return MAX_HEIGHT;
  }

  private boolean canReplace(BlockGetter level, BlockPos pos) {
    return this.canReplace.test(level.getBlockState(pos), level, pos);
  }
}
