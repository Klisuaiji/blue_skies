package com.kulisaiji.blue_skies.blocks.construction;

import com.kulisaiji.blue_skies.client.gui.menu.ToolboxMenu;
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

/** Tool box block that stores the player's tools and opens its container menu. */
public class ToolBoxBlock extends HorizontalDirectionalBlock {
  public static final MapCodec<SummoningTableBlock> CODEC = simpleCodec(SummoningTableBlock::new);
  private static final Component CONTAINER_NAME = Component.translatable("gui.blue_skies.tool_box");
  private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

  public ToolBoxBlock(Properties properties) {
    super(properties);
  }

  public VoxelShape getShape(
      BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return (BlockState)
        this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  /**
   * Empty hand interaction. 1.21 split block interaction into a with-item and a without-item
   *
   * <p>path, so the logic above has to be reachable from here as well.
   */
  @Override
  public InteractionResult useWithoutItem(
      BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {

    return this.useItemOn(
            ItemStack.EMPTY, state, world, pos, player, InteractionHand.MAIN_HAND, hit)
        .result();
  }

  @Override
  public ItemInteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    if (world.isClientSide) {
      return ItemInteractionResult.SUCCESS;
    }

    player.openMenu(state.getMenuProvider(world, pos));
    player.awardStat(SkiesStats.INTERACT_WITH_TOOL_BOX);
    return ItemInteractionResult.CONSUME;
  }

  public MenuProvider getMenuProvider(BlockState state, Level world, BlockPos pos) {
    return new SimpleMenuProvider(
        (id, inventory, player) ->
            new ToolboxMenu(id, inventory, ContainerLevelAccess.create(world, pos)),
        CONTAINER_NAME);
  }

  protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
    builder.add(new Property[] {FACING});
  }

  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }
}
