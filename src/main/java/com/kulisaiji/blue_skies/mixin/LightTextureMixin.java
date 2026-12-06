package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.BlueSkiesConfig;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caps the ambient brightness of the Blue Skies sky dimensions.
 *
 * <p>1.20.4 patched a raw local-variable slot inside {@code LightTexture#updateLightTexture}. That
 * layout does not survive into 1.21.1: the method was restructured, the local that used to be
 * {@code f14} is now the gamma setting, and the brightness ceiling is instead expressed through the
 * darkness-gamma factor that {@code updateLightTexture} consumes.
 *
 * <p>The behaviour is therefore re-attached to {@code LightTexture#getDarknessGamma(float)}, the
 * method that produces exactly the darkness factor used to scale the lightmap. Patching its return
 * value is independent of the local-variable layout of the caller and therefore survives future
 * obfuscation or restructuring, unlike an index-based variable injection.
 *
 * <p>Note that the caller multiplies this factor by {@code options.darknessEffectScale()}, so
 * returning {@code 0} fully removes the darkness scaling while {@code 0.5} halves it, matching the
 * 1.20.4 intent of capping the sky-dimension brightness.
 */
@Mixin(value = LightTexture.class, remap = false)
/** Adjusts the darkness gamma inside the Blue Skies dimensions so they stay readable at night. */
public class LightTextureMixin {
  @Inject(at = @At("RETURN"), method = "getDarknessGamma", cancellable = true)
  private void blue_skies$limitSkyBrightness(
      float partialTick, CallbackInfoReturnable<Float> callback) {
    if (SkiesDimensions.inSkyDimension(Minecraft.getInstance().player)) {
      callback.setReturnValue(
          BlueSkiesConfig.CLIENT.shouldLimitBrightness()
              ? Math.min(callback.getReturnValue(), 0.5F)
              : 0.0F);
    }
  }
}
