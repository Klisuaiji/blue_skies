package com.kulisaiji.blue_skies.block_entity;

import com.kulisaiji.blue_skies.registries.SkiesBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Hanging sign block entity for the Blue Skies wood types. */
public class SkyHangingSignBlockEntity extends HangingSignBlockEntity {
  public SkyHangingSignBlockEntity(BlockPos pos, BlockState state) {
    super(pos, state);
  }

  public BlockEntityType<? extends SkyHangingSignBlockEntity> getType() {
    return SkiesBlockEntityTypes.SKY_HANGING_SIGN;
  }
}
