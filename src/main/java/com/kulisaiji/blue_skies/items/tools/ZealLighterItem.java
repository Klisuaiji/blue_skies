package com.kulisaiji.blue_skies.items.tools;

import com.kulisaiji.blue_skies.blocks.misc.SkyFireBlock;
import com.kulisaiji.blue_skies.blocks.portal.SkyPortalBlock;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesStructureTags;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.PortalShape;

public class ZealLighterItem extends FlintAndSteelItem {
  public ZealLighterItem(Properties builder) {
    super(builder);
  }

  public InteractionResult useOn(UseOnContext context) {
    Player player = context.getPlayer();
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockState placePos = level.getBlockState(pos);
    if (CampfireBlock.canLight(placePos)) {
      level.playSound(
          player,
          pos,
          SoundEvents.FLINTANDSTEEL_USE,
          SoundSource.BLOCKS,
          1.0F,
          level.getRandom().nextFloat() * 0.4F + 0.8F);
      level.setBlock(pos, (BlockState) placePos.setValue(BlockStateProperties.LIT, true), 11);
      if (player != null) {
        context
            .getItemInHand()
            .hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
      }

      return InteractionResult.sidedSuccess(level.isClientSide());
    } else {
      BlockPos offsetPos = pos.relative(context.getClickedFace());
      // Outside the Blue Skies dimensions the lighter has no effect on ordinary blocks; it can
      // still be used to ignite the mod's own portal frames.
      if (level.dimension().equals(Level.OVERWORLD)
          && !hasSkyPortalFrame(level, offsetPos, context.getHorizontalDirection())) {
        return InteractionResult.FAIL;
      }

      if (canLightBlock(level, offsetPos, context.getHorizontalDirection())) {
        level.playSound(
            player,
            offsetPos,
            SoundEvents.FLINTANDSTEEL_USE,
            SoundSource.BLOCKS,
            1.0F,
            level.getRandom().nextFloat() * 0.4F + 0.8F);
        BlockState fireState =
            getFire(level, offsetPos)
                .getBlock()
                .getStateForPlacement(new BlockPlaceContext(context));
        level.setBlock(offsetPos, fireState, 11);
        ItemStack stack = context.getItemInHand();
        if (player instanceof ServerPlayer serverPlayer) {
          CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, offsetPos, stack);
          stack.hurtAndBreak(1, serverPlayer, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
      } else {
        return InteractionResult.FAIL;
      }
    }
  }

  public static boolean canLightBlock(Level world, BlockPos pos, Direction facing) {
    BlockState state = world.getBlockState(pos);
    if (!state.isAir()) {
      return false;
    }

    BlockState fire = getFire(world, pos);
    return fire.canSurvive(world, pos)
        || shouldLightNetherPortal(world, pos, facing)
        || fire.getBlock() instanceof SkyFireBlock
            && SkyPortalBlock.hasPortalFrame(
                world, pos, ((SkyFireBlock) fire.getBlock()).portalBlock.get());
  }

  /** @return whether the position is part of one of the mod's two portal frames */
  private static boolean hasSkyPortalFrame(Level level, BlockPos pos, Direction facing) {
    return SkyPortalBlock.hasPortalFrame(level, pos, SkiesBlocks.everbright_portal)
        || SkyPortalBlock.hasPortalFrame(level, pos, SkiesBlocks.everdawn_portal);
  }

  public static BlockState getFire(Level level, BlockPos pos) {
    BlockState blockBelow = level.getBlockState(pos.below());
    ResourceKey<Level> dimension = level.dimension();
    BlockState fire = BaseFireBlock.getState(level, pos);
    if (fire.is(Blocks.FIRE)) {
      if (blockBelow.is(SkiesBlocks.blue_fire.baseBlocks)
          || dimension.equals(Level.OVERWORLD)
              && SkyPortalBlock.hasPortalFrame(level, pos, SkiesBlocks.everbright_portal)) {
        return SkiesBlocks.blue_fire.defaultBlockState();
      }

      if (blockBelow.is(SkiesBlocks.black_fire.baseBlocks)
          || dimension.equals(Level.OVERWORLD)
              && SkyPortalBlock.hasPortalFrame(level, pos, SkiesBlocks.everdawn_portal)) {
        return SkiesBlocks.black_fire.defaultBlockState();
      }

      // Everdawn (eternal dawn) burns with soul fire, except inside the dungeon towers where the
      // regular flame is kept so that the structures themselves stay lit the vanilla way.
      if (dimension.equals(SkiesDimensions.everdawnKey())) {
        return isInsideDungeon(level, pos)
            ? fire
            : SkiesBlocks.blue_fire.defaultBlockState();
      }

      // Everbright (eternal daylight) keeps ordinary fire.
      if (dimension.equals(SkiesDimensions.everbrightKey())) {
        return fire;
      }
    }

    return fire;
  }

  /** @return whether the position belongs to a Blue Skies dungeon (the wizard/witch towers included) */
  private static boolean isInsideDungeon(Level level, BlockPos pos) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return false;
    }

    return serverLevel
        .structureManager()
        .getStructureWithPieceAt(pos, SkiesStructureTags.DUNGEONS)
        .isValid();
  }

  private static boolean shouldLightNetherPortal(Level world, BlockPos pos, Direction facing) {
    if (world.dimension() != Level.OVERWORLD && world.dimension() != Level.NETHER) {
      return false;
    }

    MutableBlockPos mutablePos = pos.mutable();
    boolean flag = false;

    for (Direction direction : Direction.values()) {
      if (world.getBlockState(mutablePos.set(pos).move(direction)).is(Blocks.OBSIDIAN)) {
        flag = true;
        break;
      }
    }

    return flag
        && PortalShape.findEmptyPortalShape(world, pos, facing.getCounterClockWise().getAxis())
            .isPresent();
  }
}
