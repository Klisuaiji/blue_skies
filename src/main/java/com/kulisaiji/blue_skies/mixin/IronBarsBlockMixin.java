package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.IronBarsBlockHooks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes Blue Skies glass-like blocks connect to iron bars.
 *
 * <p>1.21.1 keeps {@code IronBarsBlock#attachsTo(BlockState, boolean)} with the same descriptor, so
 * the injection point is unchanged.
 */
@Mixin(value = IronBarsBlock.class, remap = false)
/** Makes iron bars connect to the Blue Skies bar-like blocks. */
public class IronBarsBlockMixin {
  @Inject(at = @At("HEAD"), method = "attachsTo", cancellable = true)
  private void attachsTo(
      BlockState state, boolean solidSide, CallbackInfoReturnable<Boolean> callback) {
    if (IronBarsBlockHooks.shouldAttach(state)) {
      callback.setReturnValue(true);
    }
  }
}
