package com.legacy.blue_skies.mixin;

import com.legacy.blue_skies.asm_hooks.LevelRendererHooks;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Exposes the render layer that is currently being compiled to
 * {@link LevelRendererHooks#RENDER_TYPE}.
 *
 * <p>1.20.4 captured the render type from a local variable inside
 * {@code RenderSection$RebuildTask#compile}. That method no longer exists in 1.21.1: the
 * compilation was moved into {@code SectionCompiler#compile}, which resolves the chunk render
 * type per block state and renders it into the matching buffer.
 *
 * <p>The behaviour is therefore re-attached to {@code SectionCompiler#compile}. The chunk render
 * type resolved there is exactly the value the old code captured, and it is the same value the
 * custom emissive light logic has to know about: the Blue Skies emissive lighting is only applied
 * for render layers other than {@code RenderType#cutout()}.
 *
 * <p>The variable is captured right before it is stored so the thread-local always reflects the
 * layer that is about to be rendered, and it is cleared as soon as the compilation round finishes.
 */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionCompiler", remap = false)
public class RebuildTaskMixin {
   @ModifyVariable(at = @At("STORE"), method = "compile")
   private RenderType storeRenderType(RenderType original) {
      LevelRendererHooks.RENDER_TYPE.set(original);
      return original;
   }

   @Inject(at = @At("RETURN"), method = "compile")
   private void nullRenderType(CallbackInfoReturnable<?> callback) {
      LevelRendererHooks.RENDER_TYPE.set(null);
   }
}
