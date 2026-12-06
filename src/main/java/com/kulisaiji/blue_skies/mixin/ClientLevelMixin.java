package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.ClientLevelHooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses client-side particles that Blue Skies replaces with custom visuals.
 *
 * <p>1.21.1 keeps {@code ClientLevel#addParticle(ParticleOptions, double, double, double, double,
 * double, double)}, so the injection point is unchanged.
 */
@Mixin(value = ClientLevel.class, remap = false)
/**
 * Routes Blue Skies particle spawning through the client level so they appear without a server
 * packet.
 */
public class ClientLevelMixin {
  @Inject(at = @At("HEAD"), method = "addParticle", cancellable = true)
  private void addParticle(
      ParticleOptions particleData,
      double x,
      double y,
      double z,
      double xSpeed,
      double ySpeed,
      double zSpeed,
      CallbackInfo callback) {
    if (ClientLevelHooks.shouldCancelParticle(particleData, x, y, z, (ClientLevel) (Object) this)) {
      callback.cancel();
    }
  }
}
