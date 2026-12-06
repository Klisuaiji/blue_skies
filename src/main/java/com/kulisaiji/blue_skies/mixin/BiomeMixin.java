package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.BiomeHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Disables vanilla snow accumulation inside the Blue Skies dimensions.
 *
 * <p>1.21.1 keeps {@code Biome#shouldSnow(LevelReader, BlockPos)} with the same descriptor as
 * 1.20.4, so the injection point is unchanged. The hook itself lives in {@link BiomeHooks} so the
 * dimension check stays in one place.
 */
@Mixin(value = Biome.class, remap = false)
/**
 * Hooks {@link Biome#shouldSnow} so Blue Skies biomes can keep snow cover consistent with their own
 * surface rules.
 */
public class BiomeMixin {
  @Inject(
      at = @At("HEAD"),
      method = "shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z",
      cancellable = true)
  private void preventSnow(
      LevelReader worldIn, BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
    if (BiomeHooks.preventSnow((Biome) (Object) this, worldIn, pos)) {
      callback.setReturnValue(false);
    }
  }
}
