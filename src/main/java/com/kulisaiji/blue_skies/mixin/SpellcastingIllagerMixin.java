package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.SpellcasterIllagerHooks;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cancels the vanilla illager spell cast animation in favour of the Blue Skies variant.
 *
 * <p>1.21.1 still assigns the current spell from {@code SpellcasterIllager#getCurrentSpell()}
 * inside {@code tick()}, so the injection point is unchanged. The method became {@code protected}
 * in 1.21.1, which does not affect the descriptor used for remapping.
 */
@Mixin(value = SpellcasterIllager.class, remap = false)
/** Drives the Blue Skies spell-casting behaviour on evoker-style illagers. */
public class SpellcastingIllagerMixin {
  @Inject(
      at =
          @At(
              value = "INVOKE_ASSIGN",
              target =
                  "Lnet/minecraft/world/entity/monster/SpellcasterIllager;getCurrentSpell()Lnet/minecraft/world/entity/monster/SpellcasterIllager$IllagerSpell;"),
      method = "tick",
      cancellable = true)
  private void tick(CallbackInfo callback) {
    if (SpellcasterIllagerHooks.shouldCancelParticles((SpellcasterIllager) (Object) this)) {
      callback.cancel();
    }
  }
}
