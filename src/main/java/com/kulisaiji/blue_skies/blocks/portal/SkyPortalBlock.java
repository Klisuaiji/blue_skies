package com.kulisaiji.blue_skies.blocks.portal;

import com.google.common.collect.ImmutableList;
import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesStructureTags;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import com.kulisaiji.blue_skies.registries.SkiesParticles;
import com.kulisaiji.blue_skies.registries.SkiesSounds;
import com.kulisaiji.blue_skies.util.LogicUtil;
import com.kulisaiji.blue_skies.lib.gel.api.block.GelPortalBlock;
import com.kulisaiji.blue_skies.lib.gel.api.dimension.portal.GelPortalForcer;
import com.kulisaiji.blue_skies.lib.gel.api.dimension.portal.GelPortalShape;
import com.kulisaiji.blue_skies.lib.gel.api.structure.StructureAccessHelper;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.BlockUtil.FoundRectangle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Portal block that links the two Blue Skies dimensions; the actual teleport logic lives in the
 * Structure Gel portal framework.
 */
public abstract class SkyPortalBlock extends GelPortalBlock {
  public static final List<Block> ALLOWED_INSIDE_BLOCKS =
      ImmutableList.of(
          Blocks.FIRE,
          SkiesBlocks.blue_fire,
          SkiesBlocks.black_fire,
          SkiesBlocks.upsidedown_blue_fire,
          SkiesBlocks.upsidedown_black_fire);
  private final boolean isEverbright = this.isEverbright();

  public SkyPortalBlock(Properties props) {
    super(props);
  }

  public static final Properties makeProps() {
    return Properties.ofFullCopy(Blocks.NETHER_PORTAL).lootFrom(() -> Blocks.AIR);
  }

  @OnlyIn(Dist.CLIENT)
  public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
    if (rand.nextInt(190) == 0) {
      if (this == SkiesBlocks.everdawn_portal) {
        worldIn.playLocalSound(
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            SkiesSounds.BLOCK_EVERDAWN_PORTAL,
            SoundSource.BLOCKS,
            0.3F,
            1.0F,
            false);
      } else {
        worldIn.playLocalSound(
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            SkiesSounds.BLOCK_EVERBRIGHT_PORTAL,
            SoundSource.BLOCKS,
            0.4F,
            rand.nextFloat() * 0.4F + 0.8F,
            false);
      }
    }

    for (int i = 0; i < 2; i++) {
      double x = LogicUtil.plusOrMinus(pos.getX() + 0.5, 0.45, rand);
      double y = LogicUtil.plusOrMinus(pos.getY() + 0.5, 0.45, rand);
      double z = LogicUtil.plusOrMinus(pos.getZ() + 0.5, 0.45, rand);
      double dx = LogicUtil.plusOrMinus(0.06, rand);
      double dy = this.isEverbright ? -1.0E-4 : 1.0E-4;
      double dz = LogicUtil.plusOrMinus(0.001, rand);
      if (stateIn.getValue(AXIS) == Axis.X) {
        dx = LogicUtil.plusOrMinus(0.001, rand);
        dz = LogicUtil.plusOrMinus(0.06, rand);
        z = pos.getZ() + 0.5;
      } else {
        x = pos.getX() + 0.5;
      }

      worldIn.addParticle(
          this.isEverbright ? SkiesParticles.EVERBRIGHT_PORTAL : SkiesParticles.EVERDAWN_PORTAL,
          x,
          y,
          z,
          dx,
          dy,
          dz);
    }
  }

  public void setPlacedBy(
      Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    BlockState frameBlock = this.getFrameBlock();

    for (int y = -1; y <= 3; y++) {
      if (placer.getDirection() != Direction.NORTH && placer.getDirection() != Direction.SOUTH) {
        for (int z = -1; z <= 2; z++) {
          worldIn.setBlock(pos.offset(0, y, z), frameBlock, 18);
        }
      } else {
        for (int x = -1; x <= 2; x++) {
          worldIn.setBlock(pos.offset(x, y, 0), frameBlock, 18);
        }
      }
    }

    for (int y = 0; y <= 2; y++) {
      if (placer.getDirection() != Direction.NORTH && placer.getDirection() != Direction.SOUTH) {
        for (int z = 0; z <= 1; z++) {
          worldIn.setBlock(
              pos.offset(0, y, z),
              (BlockState) this.defaultBlockState().setValue(AXIS, Axis.Z),
              18);
        }
      } else {
        for (int x = 0; x <= 1; x++) {
          worldIn.setBlock(
              pos.offset(x, y, 0),
              (BlockState) this.defaultBlockState().setValue(AXIS, Axis.X),
              18);
        }
      }
    }
  }

  @OnlyIn(Dist.CLIENT)
  public SoundInstance getTriggerSound() {
    return this.isEverbright
        ? SimpleSoundInstance.forLocalAmbience(
            SkiesSounds.BLOCK_EVERBRIGHT_PORTAL_TRIGGER,
            new Random().nextFloat() * 0.2F + 0.9F,
            0.4F)
        : SimpleSoundInstance.forLocalAmbience(
            SkiesSounds.BLOCK_EVERDAWN_PORTAL_TRIGGER,
            new Random().nextFloat() * 0.2F + 0.9F,
            0.35F);
  }

  @OnlyIn(Dist.CLIENT)
  public SoundInstance getTravelSound() {
    return this.isEverbright
        ? SimpleSoundInstance.forLocalAmbience(
            SkiesSounds.BLOCK_EVERBRIGHT_PORTAL_TRAVEL,
            new Random().nextFloat() * 0.4F + 0.8F,
            1.0F)
        : SimpleSoundInstance.forLocalAmbience(
            SkiesSounds.BLOCK_EVERDAWN_PORTAL_TRAVEL, new Random().nextFloat() * 0.2F + 0.9F, 1.0F);
  }

  /**
   * Server side counterpart of {@link #getTravelSound()}: played at the arrival position instead
   * of the hardcoded vanilla nether portal travel sound.
   */
  @Override
  public net.minecraft.sounds.SoundEvent getTravelSoundEvent() {
    return this.isEverbright
        ? SkiesSounds.BLOCK_EVERBRIGHT_PORTAL_TRAVEL
        : SkiesSounds.BLOCK_EVERDAWN_PORTAL_TRAVEL;
  }

  abstract boolean isEverbright();

  /**
   * The frame block of this portal. Used both for placing the frame by hand and by the portal
   * forcer when it has to create a new portal in the destination dimension.
   */
  @Override
  public abstract BlockState getFrameBlock();

  /**
   * The block that ignites this portal. Kept in sync with {@link #ALLOWED_INSIDE_BLOCKS} so that
   * fire variants still count as valid portal material.
   */
  @Override
  public abstract BlockState getIgnitionBlock();

  /** The POI type that marks a placed portal block of this kind. */
  @Override
  public abstract ResourceKey<PoiType> getPortalPoi();

  /** The dimension this portal leads to. */
  @Override
  public abstract ResourceKey<Level> getDestination();

  /** The dimension this portal was originally built in. */
  @Override
  public abstract ResourceKey<Level> getSource();

  /**
   * Blue Skies portals are built on the surface of the destination dimension, matching the
   * behaviour the mod had with the old structure_gel teleporter.
   */
  @Override
  public GelPortalForcer.PortalCreator getPortalCreator() {
    return GelPortalForcer.PortalCreator.SURFACE_BIASED;
  }

  /**
   * Fire (and the mod's coloured fire variants) may sit inside a portal frame, so it has to be
   * treated as replaceable material while the portal shape is calculated.
   */
  @Override
  public boolean canReplace(BlockState state, BlockGetter level, BlockPos pos) {
    return state.isAir() || state.is(this) || ALLOWED_INSIDE_BLOCKS.contains(state.getBlock());
  }

  /**
   * @return True if there is a valid portal frame (of any axis) at the given position.
   */
  public static boolean hasPortalFrame(Level level, BlockPos pos, GelPortalBlock portal) {
    Optional<GelPortalShape> shape =
        portal.getPortalFinder().findPortalShape(level, pos, GelPortalShape::isValid, Axis.X);
    return shape.isPresent();
  }

  /**
   * @return True if a portal was successfully lit at the given position.
   */
  public static boolean lightPortal(Level level, BlockPos pos, GelPortalBlock portal) {
    if (!portal.inPortalDimension(level.dimension())) {
      return false;
    }

    Optional<GelPortalShape> shape =
        portal.getPortalFinder().findEmptyPortalShape(level, pos, Axis.X);
    if (shape.isEmpty()) {
      return false;
    }

    shape.get().createPortalBlocks(level);
    return true;
  }

  /**
   * Forcer used by Blue Skies portals. It behaves exactly like the stock forcer, except that the
   * search/create position is shifted away from dungeon structures so that portals never end up
   * inside a dungeon.
   */
  public static class SkyPortalForcer extends GelPortalForcer {
    public SkyPortalForcer(ServerLevel level, GelPortalBlock portal) {
      super(level, portal);
    }

    @Override
    public Optional<BlockPos> findClosestPortalPosition(
        BlockPos exitPos, int searchRadius, WorldBorder worldBorder) {
      Optional<BlockPos> result =
          super.findClosestPortalPosition(exitPos, searchRadius, worldBorder);
      if (result.isPresent()) {
        return result;
      }

      return super.findClosestPortalPosition(
          shiftPosition(this.level, exitPos), searchRadius, worldBorder);
    }

    @Override
    public Optional<FoundRectangle> createPortal(
        GelPortalForcer portalForcer, BlockPos pos, Axis axis) {
      return super.createPortal(portalForcer, shiftPosition(this.level, pos), axis);
    }
  }

  @Override
  public GelPortalForcer getPortalForcer(ServerLevel from) {
    return new SkyPortalForcer(from, this);
  }

  /** Moves the given position north until it is no longer within range of a dungeon structure. */
  private static BlockPos shiftPosition(ServerLevel destWorld, BlockPos startPos) {
    BlockPos newPos = startPos;
    ResourceKey<Level> destWorldKey = destWorld.dimension();
    ResourceLocation destWorldLocation = destWorldKey.location();
    if (destWorldLocation.equals(SkiesDimensions.EVERBRIGHT_ID)
        || destWorldLocation.equals(SkiesDimensions.EVERDAWN_ID)) {
      int moves = 0;

      boolean shiftPortal;
      do {
        shiftPortal = false;
        if (StructureAccessHelper.hasStructureChunkInRange(
            destWorld.getChunkSource().getGeneratorState(),
            SkiesStructureTags.DUNGEONS,
            destWorld.registryAccess(),
            new ChunkPos(newPos),
            1)) {
          shiftPortal = true;
          newPos = newPos.north(64);
          moves++;
          break;
        }

        if (moves > 10) {
          BlueSkies.LOGGER.info("Hit the portal position distance shifting limit.");
          break;
        }
      } while (shiftPortal);
    }

    return newPos;
  }
}
