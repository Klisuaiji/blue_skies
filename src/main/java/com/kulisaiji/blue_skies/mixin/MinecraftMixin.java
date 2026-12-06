package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.items.tools.weapons.AlchemyScrollItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the alchemy scroll be cast while a shield is up.
 *
 * <p>Vanilla stops item use entirely while an item is being used ({@code isHandsBusy}), so holding
 * a shield in one hand made the scroll in the other hand unreachable: every right-click went to the
 * shield, and the scroll could only be used after lowering the guard. The scroll itself handles the
 * cast without taking over the use slot, so the block is kept; this hook only has to deliver the
 * right-click to the other hand.
 */
@Mixin(value = Minecraft.class, remap = false)
public class MinecraftMixin {
  @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
  private void blueSkies$castScrollWhileBlocking(CallbackInfo callback) {
    Minecraft self = (Minecraft) (Object) this;
    LocalPlayer player = self.player;
    if (player == null || self.gameMode == null || self.hitResult == null) {
      return;
    }
    if (self.hitResult.getType() == HitResult.Type.ENTITY) {
      // Aiming at an entity is an interaction, not a cast.
      return;
    }
    if (!player.isUsingItem() || !(player.getUseItem().getItem() instanceof ShieldItem)) {
      return;
    }

    InteractionHand blockingHand = player.getUsedItemHand();
    InteractionHand freeHand =
        blockingHand == InteractionHand.MAIN_HAND
            ? InteractionHand.OFF_HAND
            : InteractionHand.MAIN_HAND;
    ItemStack stack = player.getItemInHand(freeHand);
    if (!(stack.getItem() instanceof AlchemyScrollItem)) {
      return;
    }
    if (stack.isEmpty() || player.getCooldowns().isOnCooldown(stack.getItem())) {
      // Holding the button must not queue a cast every tick; one cast per scroll cooldown is enough.
      return;
    }

    self.gameMode.useItem(player, freeHand);
    player.swing(freeHand);
    callback.cancel();
  }
}
