package com.kulisaiji.blue_skies.asm_hooks;

import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import net.minecraft.world.level.block.state.BlockState;

public class IronBarsBlockHooks {
  public static boolean shouldAttach(BlockState state) {
    return state.getBlock() == SkiesBlocks.nature_keystone;
  }
}
