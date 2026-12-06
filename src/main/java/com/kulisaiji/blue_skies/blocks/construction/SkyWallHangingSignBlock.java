package com.kulisaiji.blue_skies.blocks.construction;

import com.kulisaiji.blue_skies.block_entity.SkyHangingSignBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Blue Skies Wall Hanging Sign block. */
public class SkyWallHangingSignBlock extends WallHangingSignBlock {
  public SkyWallHangingSignBlock(Properties properties, WoodType type) {
    super(type, properties);
  }

  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new SkyHangingSignBlockEntity(pos, state);
  }
}
