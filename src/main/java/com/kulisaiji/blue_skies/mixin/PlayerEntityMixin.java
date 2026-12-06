package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.PlayerHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the player mounted while a Blue Skies mount forbids dismounting, and applies the Blue Skies
 * tool mining-speed modifier.
 *
 * <p>NeoForge 1.21.1 moved the position-aware mining-speed calculation into {@code
 * Player#getDigSpeed(BlockState, BlockPos)}. The deprecated {@code getDestroySpeed(BlockState)}
 * method is now only a delegating wrapper and no longer contains the local speed variable modified
 * by the original injection. Target the live calculation and pass its actual block position through
 * to the Blue Skies hook.
 */
@Mixin(value = Player.class, remap = false)
/** Prevents the player from being forced off Blue Skies mounts by vanilla riding checks. */
public class PlayerEntityMixin {
  @Inject(at = @At("HEAD"), method = "wantsToStopRiding", cancellable = true)
  private void wantsToStopRiding(CallbackInfoReturnable<Boolean> callback) {
    if (PlayerHooks.cannotDismount((Player) (Object) this)) {
      callback.setReturnValue(false);
    }
  }

  @ModifyVariable(
      at = @At(value = "STORE", ordinal = 0),
      method =
          "getDigSpeed(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)F")
  private float changeBreakSpeed(float speed, BlockState state, BlockPos pos) {
    Player player = (Player) (Object) this;
    return PlayerHooks.modifyBreakSpeed(speed, state, pos, player);
  }
}
