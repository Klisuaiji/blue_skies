package com.kulisaiji.blue_skies.blocks.construction;

import com.kulisaiji.blue_skies.client.gui.menu.SummoningTableMenu;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesStats;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Summoning table used together with the summoning tome; it opens the summon menu. */
public class SummoningTableBlock extends HorizontalDirectionalBlock {
  public static final MapCodec<SummoningTableBlock> CODEC = simpleCodec(SummoningTableBlock::new);
  private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);

  public SummoningTableBlock(Properties builder) {
    super(builder);
  }

  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return (BlockState)
        this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  public VoxelShape getShape(
      BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  /**
   * Empty hand interaction. 1.21 split block interaction into a with-item and a without-item
   *
   * <p>path, so the logic above has to be reachable from here as well.
   */
  @Override
  public InteractionResult useWithoutItem(
      BlockState state, Level worldIn, BlockPos pos, Player player, BlockHitResult hit) {

    return this.useItemOn(
            ItemStack.EMPTY, state, worldIn, pos, player, InteractionHand.MAIN_HAND, hit)
        .result();
  }

  @Override
  public ItemInteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level worldIn,
      BlockPos pos,
      Player player,
      InteractionHand handIn,
      BlockHitResult hit) {
    if (worldIn.isClientSide) {
      return ItemInteractionResult.SUCCESS;
    }

    player.openMenu(state.getMenuProvider(worldIn, pos));
    player.awardStat(SkiesStats.INTERACT_WITH_SUMMONING_TABLE);
    return ItemInteractionResult.CONSUME;
  }

  public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
    return new SimpleMenuProvider(
        (id, inventory, player) ->
            new SummoningTableMenu(id, inventory, ContainerLevelAccess.create(worldIn, pos)),
        Component.translatable(SkiesBlocks.summoning_table.getDescriptionId()));
  }

  protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
    builder.add(new Property[] {FACING});
  }

  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }
}
