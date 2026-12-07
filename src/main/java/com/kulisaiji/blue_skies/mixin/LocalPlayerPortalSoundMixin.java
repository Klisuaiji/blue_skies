package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.blocks.portal.SkyPortalBlock;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces vanilla's hardcoded nether portal "trigger" sound with the sound of the portal the
 * player is actually standing in.
 *
 * <p>Vanilla {@link LocalPlayer#handleConfusionTransitionEffect(boolean)} plays
 * {@code SoundEvents.PORTAL_TRIGGER} directly through the sound manager, which means a Blue Skies
 * portal would otherwise play the vanilla nether portal sound and clash with its own ambient
 * portal sound.
 */
@Mixin(value = LocalPlayer.class, remap = false)
public class LocalPlayerPortalSoundMixin {
  @Redirect(
      method = "handleConfusionTransitionEffect",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/sounds/SoundManager;play(Lnet/minecraft/client/resources/sounds/SoundInstance;)V"))
  private void blueSkies$playPortalTriggerSound(
      SoundManager soundManager, SoundInstance sound, boolean useConfusion) {
    SoundInstance replacement = sound;
    Entity self = (Entity) (Object) this;
    if (self.portalProcess != null && self.portalProcess.portal instanceof SkyPortalBlock skyPortal) {
      replacement = skyPortal.getTriggerSound();
    }
    soundManager.play(replacement);
  }
}
