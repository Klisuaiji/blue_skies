package com.kulisaiji.blue_skies.blocks.portal;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesStructureTags;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import com.kulisaiji.blue_skies.world.structure.StructureAccessHelper;
import java.util.Comparator;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.BlockUtil.FoundRectangle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Finds or creates the exit portal for a player or entity leaving a Blue Skies portal.
 *
 * <p>Blue Skies portals are placed on the surface (the historical "always on top block" rule) and
 * shifted away from dungeon structures when searching for a destination.
 */
public final class SkyPortalForcer {
  private static final int DEFAULT_SURFACE_HEIGHT = 70;

  private final ServerLevel level;
  private final SkyPortalBlock portalBlock;
  private final ResourceKey<PoiType> portalPoi;
  private final BlockState frameBlock;

  public SkyPortalForcer(ServerLevel level, SkyPortalBlock portal) {
    this.level = level;
    this.portalBlock = portal;
    this.portalPoi = portal.getPortalPoi();
    this.frameBlock = portal.getFrameBlock();
  }

  /** Finds the nearest existing portal POI, retrying from a dungeon-shifted position if needed. */
  public Optional<BlockPos> findClosestPortalPosition(
      BlockPos exitPos, int searchRadius, WorldBorder worldBorder) {
    Optional<BlockPos> result = this.findClosestPortalPositionAt(exitPos, searchRadius, worldBorder);
    if (result.isPresent()) {
      return result;
    }

    return this.findClosestPortalPositionAt(
        shiftPosition(this.level, exitPos), searchRadius, worldBorder);
  }

  private Optional<BlockPos> findClosestPortalPositionAt(
      BlockPos exitPos, int searchRadius, WorldBorder worldBorder) {
    PoiManager poiManager = this.level.getPoiManager();
    poiManager.ensureLoadedAndValid(this.level, exitPos, searchRadius);
    return poiManager
        .getInSquare(
            poi -> poi.is(this.portalPoi), exitPos, searchRadius, PoiManager.Occupancy.ANY)
        .map(PoiRecord::getPos)
        .filter(worldBorder::isWithinBounds)
        .filter(pos -> this.level.getBlockState(pos).hasProperty(SkyPortalBlock.AXIS))
        .min(
            Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(exitPos))
                .thenComparingInt(Vec3i::getY));
  }

  /** Creates a new surface portal near {@code pos}, shifted away from dungeon structures. */
  public Optional<FoundRectangle> createPortal(BlockPos pos, Axis axis) {
    BlockPos shiftedPos = shiftPosition(this.level, pos);
    Direction direction = Direction.get(AxisDirection.POSITIVE, axis);
    FoundPortalSpot spot = this.findPosition(shiftedPos, axis, direction);
    return this.createPortalAt(shiftedPos, spot.foundPos(), spot.dist(), axis, direction);
  }

  private FoundPortalSpot findPosition(BlockPos pos, Axis axis, Direction direction) {
    double dist = -1.0;
    BlockPos foundPos = null;
    double alternativeDist = -1.0;
    BlockPos alternativeFoundPos = null;
    WorldBorder worldBorder = this.level.getWorldBorder();
    int maxHeight =
        Math.min(
            this.level.getMaxBuildHeight(),
            this.level.getMinBuildHeight() + this.level.getLogicalHeight() - 1);
    int portalWidth = 1;
    BlockPos.MutableBlockPos mutablePos = pos.mutable();
    int minWidth = SkyPortalFinder.MIN_WIDTH;
    int minHeight = SkyPortalFinder.MIN_HEIGHT;

    search:
    for (BlockPos.MutableBlockPos searchPos :
        BlockPos.spiralAround(pos, 16, Direction.EAST, Direction.SOUTH)) {
      int surfaceHeight =
          Math.min(
              maxHeight,
              this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, searchPos.getX(), searchPos.getZ()));
      if (!worldBorder.isWithinBounds(searchPos)
          || !worldBorder.isWithinBounds(searchPos.move(direction, portalWidth))) {
        continue;
      }
      searchPos.move(direction.getOpposite(), portalWidth);

      for (int h = surfaceHeight; h >= this.level.getMinBuildHeight(); h--) {
        searchPos.setY(h);
        if (!this.canPortalReplaceBlock(searchPos)) {
          continue;
        }

        int hCopy = h;
        while (h > this.level.getMinBuildHeight()
            && (this.canPortalReplaceBlock(searchPos.move(Direction.DOWN))
                || this.shouldIgnoreForHeight(searchPos))) {
          h--;
        }

        if (h + 4 > maxHeight) {
          continue;
        }

        int hDelta = hCopy - h;
        if (hDelta != 0 && hDelta < 3) {
          continue;
        }

        searchPos.setY(h);
        if (!this.canHostFrame(searchPos, mutablePos, direction, 0, minWidth, minHeight)) {
          continue;
        }

        // Store the search distance and position if the portal can fit here.
        double distToStart = pos.distSqr(searchPos);
        if (this.canHostFrame(searchPos, mutablePos, direction, -1, minWidth, minHeight)
            && this.canHostFrame(searchPos, mutablePos, direction, 1, minWidth, minHeight)
            && (dist == -1.0 || dist > distToStart)) {
          dist = distToStart;
          foundPos = searchPos.immutable();
          break search;
        }

        if (dist == -1.0 && (alternativeDist == -1.0 || alternativeDist > distToStart)) {
          alternativeDist = distToStart;
          alternativeFoundPos = searchPos.immutable();
        }
      }
    }

    if (dist == -1.0 && alternativeDist != -1.0) {
      foundPos = alternativeFoundPos;
      dist = alternativeDist;
    }

    return new FoundPortalSpot(foundPos, dist);
  }

  private Optional<FoundRectangle> createPortalAt(
      BlockPos pos,
      @Nullable BlockPos foundPos,
      double dist,
      Axis axis,
      Direction direction) {
    WorldBorder worldBorder = this.level.getWorldBorder();
    int maxHeight =
        Math.min(
            this.level.getMaxBuildHeight(),
            this.level.getMinBuildHeight() + this.level.getLogicalHeight() - 1);
    BlockPos.MutableBlockPos mutablePos = pos.mutable();
    int minWidth = SkyPortalFinder.MIN_WIDTH;
    int minHeight = SkyPortalFinder.MIN_HEIGHT;

    // No valid location was found. Fall back to the default height and build a platform.
    boolean shouldMakePlatform = false;
    if (foundPos == null || dist == -1.0) {
      int lowest = Math.max(this.level.getMinBuildHeight() + 1, DEFAULT_SURFACE_HEIGHT);
      int highest = maxHeight - 9;
      if (highest < lowest) {
        return Optional.empty();
      }

      foundPos =
          new BlockPos(
              pos.getX() - direction.getStepX() * 1,
              Mth.clamp(pos.getY(), lowest, highest),
              pos.getZ() - direction.getStepZ() * 1)
              .immutable();
      foundPos = worldBorder.clampToBounds(foundPos);
      shouldMakePlatform = true;
    }

    // Create a platform and air pocket.
    if (shouldMakePlatform || this.isOverWater(foundPos.immutable(), direction)) {
      Direction sideDir = direction.getClockWise();
      for (int i = -1; i < 2; i++) { // front and back of portal
        for (int w = 0; w < minWidth; w++) { // width
          for (int y = -1; y < minHeight; y++) { // height
            BlockState state = y < 0 ? this.frameBlock : Blocks.AIR.defaultBlockState();
            mutablePos.setWithOffset(
                foundPos,
                w * direction.getStepX() + i * sideDir.getStepX(),
                y,
                w * direction.getStepZ() + i * sideDir.getStepZ());
            this.level.setBlockAndUpdate(mutablePos, state);
          }
        }
      }
    }

    // Place the frame.
    for (int w = -1; w < minWidth + 1; w++) {
      for (int y = -1; y < minHeight + 1; y++) {
        if (w == -1 || w == minWidth || y == -1 || y == minHeight) {
          mutablePos.setWithOffset(
              foundPos, w * direction.getStepX(), y, w * direction.getStepZ());
          this.level.setBlock(mutablePos, this.frameBlock, Block.UPDATE_ALL);
        }
      }
    }

    // Place the portal blocks.
    BlockState portalState =
        this.portalBlock.defaultBlockState().setValue(SkyPortalBlock.AXIS, axis);
    for (int w = 0; w < minWidth; w++) {
      for (int y = 0; y < minHeight; y++) {
        mutablePos.setWithOffset(
            foundPos, w * direction.getStepX(), y, w * direction.getStepZ());
        this.level.setBlock(
            mutablePos, portalState, Block.UPDATE_CLIENTS + Block.UPDATE_KNOWN_SHAPE);
      }
    }

    return Optional.of(new FoundRectangle(foundPos.immutable(), minWidth, minHeight));
  }

  /** @return True if extra blocks should be placed to create a platform. */
  private boolean isOverWater(BlockPos pos, Direction direction) {
    return this.level.getBlockState(pos.below()).liquid()
        && this.level.getBlockState(pos.below().relative(direction)).liquid();
  }

  private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos pos) {
    BlockState state = this.level.getBlockState(pos);
    return state.canBeReplaced() && state.getFluidState().isEmpty();
  }

  private boolean canHostFrame(
      BlockPos searchPos,
      BlockPos.MutableBlockPos mutablePos,
      Direction dir,
      int offsetScale,
      int minWidth,
      int minHeight) {
    Direction direction = dir.getClockWise();

    for (int i = -1; i < minWidth + 1; i++) {
      for (int y = -1; y < minHeight + 1; y++) {
        mutablePos.setWithOffset(
            searchPos,
            dir.getStepX() * i + direction.getStepX() * offsetScale,
            y,
            dir.getStepZ() * i + direction.getStepZ() * offsetScale);
        // Surface-biased portals may float over water, so blocks below y=0 are not checked.

        if (y >= 0 && !this.canPortalReplaceBlock(mutablePos)) {
          return false;
        }
      }
    }

    return true;
  }

  private boolean shouldIgnoreForHeight(BlockPos pos) {
    // Only applies to surface portals: ignore trees and other non-solid decoration when
    // searching downwards for the ground.
    BlockState state = this.level.getBlockState(pos);
    return state.is(BlockTags.LEAVES)
        || state.is(BlockTags.LOGS)
        || this.level.isEmptyBlock(pos)
        || (state.getCollisionShape(this.level, pos).isEmpty() && !state.liquid());
  }

  /** Moves the given position north until it is no longer within range of a dungeon structure. */
  private static BlockPos shiftPosition(ServerLevel destWorld, BlockPos startPos) {
    BlockPos newPos = startPos;
    ResourceKey<Level> destWorldKey = destWorld.dimension();
    ResourceLocation destWorldLocation = destWorldKey.location();
    if (destWorldLocation.equals(SkiesDimensions.EVERBRIGHT_ID)
        || destWorldLocation.equals(SkiesDimensions.EVERDAWN_ID)) {
      boolean shifted;
      int moves = 0;
      do {
        shifted = false;
        if (StructureAccessHelper.hasStructureChunkInRange(
            destWorld.getChunkSource().getGeneratorState(),
            SkiesStructureTags.DUNGEONS,
            destWorld.registryAccess(),
            new ChunkPos(newPos),
            1)) {
          shifted = true;
          newPos = newPos.north(64);
          moves++;
          if (moves > 10) {
            BlueSkies.LOGGER.info("Hit the portal position distance shifting limit.");
            break;
          }
        }
      } while (shifted);
    }

    return newPos;
  }

  private record FoundPortalSpot(BlockPos foundPos, double dist) {}
}
