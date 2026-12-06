package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.PlayerRendererHooks;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Uses the Blue Skies hammer arm pose when the player holds a Blue Skies hammer.
 *
 * <p>1.21.1 keeps the static {@code PlayerRenderer#getArmPose(AbstractClientPlayer,
 * InteractionHand)} helper, so the injection point is unchanged.
 */
@Mixin(value = PlayerRenderer.class, remap = false)
/** Adds the Blue Skies armour layers to the player renderer. */
public class PlayerRendererMixin {
  @Inject(
      at = @At("HEAD"),
      method =
          "getArmPose(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",
      cancellable = true)
  private static void getArmPose(
      AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<ArmPose> callback) {
    if (PlayerRendererHooks.useHammerPose(player, hand)) {
      callback.setReturnValue(ArmPose.THROW_SPEAR);
    }
  }
}
