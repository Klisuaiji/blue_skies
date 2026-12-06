package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.LevelRendererHooks;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Emits the Blue Skies emissive light level for Blue Skies light-emitting blocks.
 *
 * <p>1.21.1 keeps the static {@code LevelRenderer#getLightColor(BlockAndTintGetter, BlockState,
 * BlockPos)} overload, so the injection point is unchanged.
 */
@Mixin(value = LevelRenderer.class, remap = false)
/** Adds the Blue Skies sky and weather rendering to the vanilla level renderer. */
public class LevelRendererMixin {
  @Inject(
      at = @At("RETURN"),
      method =
          "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
      cancellable = true)
  private static void getLightColor(
      BlockAndTintGetter lightReaderIn,
      BlockState blockStateIn,
      BlockPos blockPosIn,
      CallbackInfoReturnable<Integer> callback) {
    if (LevelRendererHooks.isEmissive(blockStateIn)) {
      int light = LevelRendererHooks.getLight(lightReaderIn, blockStateIn, blockPosIn);
      if (light > (Integer) callback.getReturnValue()) {
        callback.setReturnValue(light);
      }
    }
  }
}
