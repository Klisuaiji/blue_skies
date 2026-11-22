package com.legacy.blue_skies.mixin;

import com.legacy.blue_skies.asm_hooks.PlayerHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the player mounted while a Blue Skies mount forbids dismounting, and applies the
 * Blue Skies tool mining-speed modifier.
 *
 * <p>1.21.1 changed the mining-speed entry point: {@code Player#getDigSpeed(BlockState, BlockPos)}
 * no longer exists. The equivalent logic now lives in {@code Player#getDestroySpeed(BlockState)},
 * which internally consults the inventory destroy speed and then applies mining efficiency and
 * dig-speed effects. The hook therefore only receives the block state, and the position is
 * resolved from the owning player.
 *
 * <p>The method is referenced by its simple name so the Mixin refmap can translate it to the
 * obfuscated production name, matching the convention already proven by the Structure Gel port.
 */
@Mixin(Player.class)
public class PlayerEntityMixin {
   @Inject(at = @At("HEAD"), method = "wantsToStopRiding", cancellable = true)
   private void wantsToStopRiding(CallbackInfoReturnable<Boolean> callback) {
      if (PlayerHooks.cannotDismount((Player)(Object)this)) {
         callback.setReturnValue(false);
      }
   }

   @ModifyVariable(at = @At(value = "STORE", ordinal = 0), method = "getDestroySpeed")
   private float changeBreakSpeed(float f, BlockState state) {
      Player player = (Player)(Object)this;
      BlockPos pos = player.blockPosition();
      return PlayerHooks.modifyBreakSpeed(f, state, pos, player);
   }
}
