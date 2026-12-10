package com.kulisaiji.blue_skies.world.general_features.structures;

import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Carves the small portal shrine that every gatekeeper hut is built around.
 *
 * <p>The hut templates carry no portal blocks of their own, so the shrine is assembled here: a
 * four by five frame of the dimension's stone with a lit two by three portal inside. The builder
 * looks for free space next to the hut first and only carves into terrain as a last resort.
 */
public final class GatekeeperPortalBuilder {
  private static final int[][] FRAME_CELLS = buildFrameCells();

  private GatekeeperPortalBuilder() {}

  private static int[][] buildFrameCells() {
    // x, y pairs of the 4x5 frame ring, origin at the bottom-left interior block.
    int[][] cells = new int[14][2];
    int index = 0;
    for (int x = -1; x <= 2; x++) {
      cells[index++] = new int[] {x, -1};
      cells[index++] = new int[] {x, 3};
    }
    for (int y = 0; y <= 2; y++) {
      cells[index++] = new int[] {-1, y};
      cells[index++] = new int[] {2, y};
    }
    return cells;
  }

  public static void build(
      ServerLevelAccessor level,
      BlockPos gatekeeper,
      Direction facing,
      boolean everdawn,
      RandomSource rand) {
    BlockPos base = findSpot(level, gatekeeper, facing, false);
    boolean carve = false;
    if (base == null) {
      base = findSpot(level, gatekeeper, facing, true);
      carve = true;
    }
    if (base == null) {
      return;
    }

    BlockState frame =
        (everdawn ? SkiesBlocks.lunar_stonebrick : SkiesBlocks.turquoise_stonebrick)
            .defaultBlockState();
    Direction side = facing.getClockWise();
    BlockState portal =
        (everdawn ? SkiesBlocks.everdawn_portal : SkiesBlocks.everbright_portal)
            .defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_AXIS, side.getAxis());
    if (carve) {
      for (int x = -1; x <= 2; x++) {
        for (int y = -1; y <= 3; y++) {
          level.setBlock(
              base.offset(side.getStepX() * x, y, side.getStepZ() * x),
              Blocks.AIR.defaultBlockState(),
              2);
        }
      }
    }

    for (int[] cell : FRAME_CELLS) {
      level.setBlock(
          base.offset(side.getStepX() * cell[0], cell[1], side.getStepZ() * cell[0]), frame, 2);
    }

    for (int x = 0; x <= 1; x++) {
      for (int y = 0; y <= 2; y++) {
        level.setBlock(
            base.offset(side.getStepX() * x, y, side.getStepZ() * x), portal, 2);
      }
    }

    // A little glowstone-flavoured footing keeps the shrine from floating over uneven ground.
    level.setBlock(base.below(), frame, 2);
  }

  private static BlockPos findSpot(
      ServerLevelAccessor level, BlockPos gatekeeper, Direction facing, boolean carve) {
    Direction[] order = {
      facing,
      facing.getOpposite(),
      facing.getClockWise(),
      facing.getCounterClockWise()
    };
    // Inside the hut first: neighbouring hut pieces are placed after this one and would cut
    // through a shrine that straddles a piece border.
    int from = carve ? 5 : 2;
    int to = carve ? 9 : 4;
    for (Direction dir : order) {
      for (int distance = from; distance <= to; distance++) {
        for (int dy = 0; dy >= -1; dy--) {
          BlockPos base = gatekeeper.relative(dir, distance).offset(0, dy, 0);
          if (hasRoom(level, base, dir, carve)) {
            return base;
          }
        }
      }
    }
    return null;
  }

  private static boolean hasRoom(
      ServerLevelAccessor level, BlockPos base, Direction facing, boolean carve) {
    Direction side = facing.getClockWise();
    if (level.isEmptyBlock(base.below())) {
      return false;
    }
    for (int x = -1; x <= 2; x++) {
      for (int y = 0; y <= 3; y++) {
        BlockState state =
            level.getBlockState(base.offset(side.getStepX() * x, y, side.getStepZ() * x));
        if (!carve && !state.isAir()) {
          return false;
        }
      }
    }
    return true;
  }
}
