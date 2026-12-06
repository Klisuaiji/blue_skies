package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops Blue Skies translucent blocks from rendering faces between each other.
 *
 * <p>1.21.1 keeps the static {@code Block#shouldRenderFace(BlockState, BlockGetter, BlockPos,
 * Direction, BlockPos)} helper, so the injection point is unchanged.
 */
@Mixin(value = Block.class, remap = false)
/**
 * Lets Blue Skies blocks opt out of vanilla face culling, which is required by their custom models.
 */
public class BlockMixin {
  @Inject(at = @At("HEAD"), method = "shouldRenderFace", cancellable = true)
  private static void shouldRenderFace(
      BlockState state,
      BlockGetter world,
      BlockPos pos,
      Direction dir,
      BlockPos pos2,
      CallbackInfoReturnable<Boolean> callback) {
    if (BlockHooks.isTranslucentBlock(state, world, pos, dir)) {
      callback.setReturnValue(false);
    }
  }
}
