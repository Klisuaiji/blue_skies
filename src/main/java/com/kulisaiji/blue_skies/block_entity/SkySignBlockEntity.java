package com.kulisaiji.blue_skies.block_entity;

import com.kulisaiji.blue_skies.registries.SkiesBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Sign block entity for the Blue Skies wood types. */
public class SkySignBlockEntity extends SignBlockEntity {
  public SkySignBlockEntity(BlockPos pos, BlockState state) {
    super(pos, state);
  }

  public BlockEntityType<? extends SkySignBlockEntity> getType() {
    return SkiesBlockEntityTypes.SKY_SIGN;
  }
}
