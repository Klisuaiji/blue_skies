package com.kulisaiji.blue_skies.blocks.portal;

import com.google.common.collect.ImmutableList;
import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesParticles;
import com.kulisaiji.blue_skies.registries.SkiesSounds;
import com.kulisaiji.blue_skies.util.LogicUtil;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.BlockUtil.FoundRectangle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Shared implementation of the two Blue Skies sky portals.
 *
 * <p>A portal links the Overworld with either Everbright or Everdawn. Subclasses only supply the
 * visual theme and the dimension/frame data; ignition, shape validation, teleportation and portal
 * creation are shared here.
 */
public abstract class SkyPortalBlock extends Block implements Portal {
  public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
  public static final List<Block> ALLOWED_INSIDE_BLOCKS =
      ImmutableList.of(
          Blocks.FIRE,
          SkiesBlocks.blue_fire,
          SkiesBlocks.black_fire,
          SkiesBlocks.upsidedown_blue_fire,
          SkiesBlocks.upsidedown_black_fire);

  private static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
  private static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

  private final boolean everbright;

  protected SkyPortalBlock(BlockBehaviour.Properties properties, boolean everbright) {
    super(properties);
    this.everbright = everbright;
    this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Axis.X));
  }

  public static BlockBehaviour.Properties makeProps() {
    return BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_PORTAL).lootFrom(() -> Blocks.AIR);
  }

  /** @return The dimension this portal leads to (from its source dimension). */
  public abstract ResourceKey<Level> getDestination();

  /** @return The dimension in which this portal is normally built. */
  public abstract ResourceKey<Level> getSource();

  /** @return The POI type that marks a placed portal block of this kind. */
  public abstract ResourceKey<PoiType> getPortalPoi();

  /** @return The frame block placed by hand and by the portal creator. */
  public abstract BlockState getFrameBlock();

  /** @return The fire block that ignites this portal. */
  public abstract BlockState getIgnitionBlock();

  public abstract MapCodec<? extends SkyPortalBlock> codec();

  /** @return True if the block can be part of this portal's frame. */
  public boolean isFrame(BlockState state, BlockGetter level, BlockPos pos) {
    return state.is(this.getFrameBlock().getBlock());
  }

  /**
   * @return True if the given state may be replaced while testing or filling a portal shape. Fire
   *     and portal blocks inside the frame must be treated as replaceable.
   */
  public boolean canReplace(BlockState state, BlockGetter level, BlockPos pos) {
    return state.isAir()
        || state.is(this)
        || state.is(this.getIgnitionBlock().getBlock())
        || ALLOWED_INSIDE_BLOCKS.contains(state.getBlock());
  }

  public SkyPortalFinder getPortalFinder() {
    return new SkyPortalFinder(this);
  }

  public SkyPortalForcer getPortalForcer(ServerLevel from) {
    return new SkyPortalForcer(from, this);
  }

  public boolean inPortalDimension(ResourceKey<Level> levelKey) {
    return levelKey.equals(this.getSource()) || levelKey.equals(this.getDestination());
  }

  /**
   * @return True if there is a valid portal frame (of any axis) at the given position.
   */
  public static boolean hasPortalFrame(Level level, BlockPos pos, SkyPortalBlock portal) {
    Optional<SkyPortalShape> shape =
        portal.getPortalFinder().findPortalShape(level, pos, SkyPortalShape::isValid, Axis.X);
    return shape.isPresent();
  }

  /**
   * @return True if a portal was successfully lit at the given position.
   */
  public static boolean lightPortal(Level level, BlockPos pos, SkyPortalBlock portal) {
    if (!portal.inPortalDimension(level.dimension())) {
      return false;
    }

    Optional<SkyPortalShape> shape =
        portal.getPortalFinder().findEmptyPortalShape(level, pos, Axis.X);
    if (shape.isEmpty()) {
      return false;
    }

    shape.get().createPortalBlocks(level);
    return true;
  }

  @OnlyIn(Dist.CLIENT)
  public SoundInstance getTriggerSound() {
    return this.everbright
        ? SimpleSoundInstance.forLocalAmbience(
            SkiesSounds.BLOCK_EVERBRIGHT_PORTAL_TRIGGER,
            new Random().nextFloat() * 0.2F + 0.9F,
            0.4F)
        : SimpleSoundInstance.forLocalAmbience(
            SkiesSounds.BLOCK_EVERDAWN_PORTAL_TRIGGER,
            new Random().nextFloat() * 0.2F + 0.9F,
            0.35F);
  }

  /**
   * Server side counterpart of the client sound: played at the arrival position instead of the
   * hardcoded vanilla nether portal travel sound.
   */
  public SoundEvent getTravelSoundEvent() {
    return this.everbright
        ? SkiesSounds.BLOCK_EVERBRIGHT_PORTAL_TRAVEL
        : SkiesSounds.BLOCK_EVERDAWN_PORTAL_TRAVEL;
  }

  /** Builds the post-teleport hook that plays the travel sound at the arrival position. */
  protected static DimensionTransition.PostDimensionTransition createTravelSoundTransition(
      SoundEvent sound) {
    return entity -> {
      if (entity.level() instanceof ServerLevel serverLevel) {
        serverLevel.playSound(
            null,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            sound,
            SoundSource.PLAYERS,
            0.65F,
            1.0F);
      }
    };
  }

  @OnlyIn(Dist.CLIENT)
  @Override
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
      double dy = this.everbright ? -1.0E-4 : 1.0E-4;
      double dz = LogicUtil.plusOrMinus(0.001, rand);
      if (stateIn.getValue(AXIS) == Axis.X) {
        dx = LogicUtil.plusOrMinus(0.001, rand);
        dz = LogicUtil.plusOrMinus(0.06, rand);
        z = pos.getZ() + 0.5;
      } else {
        x = pos.getX() + 0.5;
      }

      worldIn.addParticle(
          this.everbright ? SkiesParticles.EVERBRIGHT_PORTAL : SkiesParticles.EVERDAWN_PORTAL,
          x,
          y,
          z,
          dx,
          dy,
          dz);
    }
  }

  @Override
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
              pos.offset(0, y, z), this.defaultBlockState().setValue(AXIS, Axis.Z), 18);
        }
      } else {
        for (int x = 0; x <= 1; x++) {
          worldIn.setBlock(
              pos.offset(x, y, 0), this.defaultBlockState().setValue(AXIS, Axis.X), 18);
        }
      }
    }
  }

  @Override
  protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    if (entity.canUsePortal(true)) {
      entity.setAsInsidePortal(this, pos);
    }
  }

  @Override
  public int getPortalTransitionTime(ServerLevel level, Entity entity) {
    if (Blocks.NETHER_PORTAL instanceof Portal portal) {
      return portal.getPortalTransitionTime(level, entity);
    }

    // Copied from the nether portal block for compatibility with mods that customise it.
    return entity instanceof Player player
        ? Math.max(
            0,
            level
                .getGameRules()
                .getInt(
                    player.getAbilities().invulnerable
                        ? GameRules.RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY
                        : GameRules.RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY))
        : 0;
  }

  @Nullable
  @Override
  public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos entryPos) {
    ResourceKey<Level> destKey =
        level.dimension().equals(this.getDestination()) ? this.getSource() : this.getDestination();
    ServerLevel destination = level.getServer().getLevel(destKey);
    if (destination == null) {
      return null;
    }

    double teleportScale = DimensionType.getTeleportationScale(level.dimensionType(), destination.dimensionType());
    int searchRadius = Math.max((int) (16 * teleportScale), 16);
    WorldBorder worldBorder = destination.getWorldBorder();
    BlockPos exitPos =
        worldBorder.clampToBounds(
            entity.getX() * teleportScale, entity.getY(), entity.getZ() * teleportScale);
    return getExitPortal(
        destination,
        entity,
        entryPos,
        exitPos,
        searchRadius,
        worldBorder,
        this.getPortalForcer(destination),
        this.getTravelSoundEvent());
  }

  @Nullable
  public static DimensionTransition getExitPortal(
      ServerLevel level,
      Entity entity,
      BlockPos entryPos,
      BlockPos exitPos,
      int searchRadius,
      WorldBorder worldBorder,
      SkyPortalForcer portalForcer,
      SoundEvent travelSound) {
    Optional<BlockPos> closestPortal =
        portalForcer.findClosestPortalPosition(exitPos, searchRadius, worldBorder);
    FoundRectangle rectangle;
    DimensionTransition.PostDimensionTransition postTeleport;
    if (closestPortal.isPresent()) {
      BlockPos blockpos = closestPortal.get();
      BlockState portalState = level.getBlockState(blockpos);
      rectangle =
          BlockUtil.getLargestRectangleAround(
              blockpos,
              portalState.getValue(AXIS),
              21,
              Axis.Y,
              21,
              p -> level.getBlockState(p) == portalState);
      postTeleport = createTravelSoundTransition(travelSound).then(e -> e.placePortalTicket(blockpos));
    } else {
      Axis axis = entity.level().getBlockState(entryPos).getOptionalValue(AXIS).orElse(Axis.X);
      Optional<FoundRectangle> createdPortal = portalForcer.createPortal(exitPos, axis);
      if (createdPortal.isEmpty()) {
        BlueSkies.LOGGER.error("Unable to create a portal, likely target out of worldborder");
        return null;
      }

      rectangle = createdPortal.get();
      postTeleport =
          createTravelSoundTransition(travelSound).then(DimensionTransition.PLACE_PORTAL_TICKET);
    }

    return getDimensionTransitionFromExit(entity, entryPos, rectangle, level, postTeleport);
  }

  public static DimensionTransition getDimensionTransitionFromExit(
      Entity entity,
      BlockPos entryPos,
      FoundRectangle rect,
      ServerLevel level,
      DimensionTransition.PostDimensionTransition postTeleport) {
    BlockState state = entity.level().getBlockState(entryPos);
    Axis axis;
    Vec3 relativePos;
    if (state.hasProperty(AXIS)) {
      axis = state.getValue(AXIS);
      FoundRectangle entryRectangle =
          BlockUtil.getLargestRectangleAround(
              entryPos, axis, 21, Axis.Y, 21, p -> entity.level().getBlockState(p) == state);
      relativePos = entity.getRelativePortalPosition(axis, entryRectangle);
    } else {
      axis = Axis.X;
      relativePos = new Vec3(0.5, 0.0, 0.0);
    }

    return createDimensionTransition(level, rect, axis, relativePos, entity, postTeleport);
  }

  public static DimensionTransition createDimensionTransition(
      ServerLevel level,
      FoundRectangle rect,
      Axis axis,
      Vec3 relativePos,
      Entity entity,
      DimensionTransition.PostDimensionTransition postTeleport) {
    BlockPos blockpos = rect.minCorner;
    BlockState blockstate = level.getBlockState(blockpos);
    Axis portalAxis = blockstate.getOptionalValue(AXIS).orElse(Axis.X);
    double axis1Size = rect.axis1Size;
    double axis2Size = rect.axis2Size;
    EntityDimensions entityDimensions = entity.getDimensions(entity.getPose());
    int yRotOffset = axis == portalAxis ? 0 : 90;
    double xOffset = entityDimensions.width() / 2.0 + (axis1Size - entityDimensions.width()) * relativePos.x();
    double yOffset = (axis2Size - entityDimensions.height()) * relativePos.y();
    double zOffset = 0.5 + relativePos.z();
    boolean alongX = portalAxis == Axis.X;
    Vec3 target =
        new Vec3(
            blockpos.getX() + (alongX ? xOffset : zOffset),
            blockpos.getY() + yOffset,
            blockpos.getZ() + (alongX ? zOffset : xOffset));
    Vec3 freePos = PortalShape.findCollisionFreePosition(target, level, entity, entityDimensions);
    return new DimensionTransition(level, freePos, Vec3.ZERO, (float) yRotOffset, 0.0F, postTeleport);
  }

  @Override
  public Portal.Transition getLocalTransition() {
    return Portal.Transition.CONFUSION;
  }

  @Override
  protected BlockState updateShape(
      BlockState state,
      Direction updateDir,
      BlockState updateState,
      LevelAccessor level,
      BlockPos pos,
      BlockPos updatePos) {
    Axis updateAxis = updateDir.getAxis();
    Axis axis = state.getValue(AXIS);
    boolean axisChanged = axis != updateAxis && updateAxis.isHorizontal();
    return !axisChanged
            && !updateState.is(this)
            && !this.getPortalFinder().findAnyShape(level, pos, axis).isComplete()
        ? Blocks.AIR.defaultBlockState()
        : super.updateShape(state, updateDir, updateState, level, pos, updatePos);
  }

  @Override
  public VoxelShape getShape(
      BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return state.getValue(AXIS) == Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
  }

  @Override
  public ItemStack getCloneItemStack(LevelReader level, BlockPos blockPos, BlockState state) {
    return ItemStack.EMPTY;
  }

  @Override
  public BlockState rotate(BlockState state, Rotation rotation) {
    return switch (rotation) {
      case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> switch (state.getValue(AXIS)) {
        case Z -> state.setValue(AXIS, Axis.X);
        case X -> state.setValue(AXIS, Axis.Z);
        default -> state;
      };
      default -> state;
    };
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(AXIS);
  }
}
