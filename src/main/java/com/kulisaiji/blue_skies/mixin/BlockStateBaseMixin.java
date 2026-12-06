package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.blocks.util.MapColors;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Applies Blue Skies map colors at query time.
 *
 * <p>Block states are immutable in Minecraft 1.21.1. The former implementation attempted to mutate
 * private state fields after construction; this mixin keeps the same per-block color table while
 * leaving vanilla state instances intact.
 */
@Mixin(value = BlockBehaviour.BlockStateBase.class, remap = false)
/** Supplies map colours for Blue Skies blocks that do not map onto a vanilla material. */
public abstract class BlockStateBaseMixin {
  @ModifyReturnValue(remap = false, method = "getMapColor", at = @At("RETURN"))
  private MapColor blue_skies$applyMapColorOverride(
      MapColor original, BlockGetter level, BlockPos pos) {
    return MapColors.getMapColor((BlockState) (Object) this, original);
  }
}
