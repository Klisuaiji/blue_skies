package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.LivingEntityHooks;
import com.kulisaiji.blue_skies.items.util.IFalsiteItem;
import com.kulisaiji.blue_skies.registries.SkiesSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Blue Skies armor-value override, mount dismount repositioning and the Falsite break sound.
 *
 * <p>1.21.1 keeps {@code getArmorValue()}, {@code dismountVehicle(Entity)} and {@code
 * breakItem(ItemStack)} with the same descriptors, so the injection points are unchanged.
 */
@Mixin(value = LivingEntity.class, remap = false)
/** Hooks armour calculation, break-item sound and dismount handling for Blue Skies content. */
public class LivingEntityMixin {
  @Inject(at = @At("RETURN"), method = "getArmorValue", cancellable = true)
  private void getArmorValue(CallbackInfoReturnable<Integer> callback) {
    callback.setReturnValue(
        LivingEntityHooks.getArmorValue(
            (Integer) callback.getReturnValue(), (LivingEntity) (Object) this));
  }

  @Inject(at = @At("HEAD"), method = "dismountVehicle", cancellable = true)
  private void dismountVehicle(Entity mount, CallbackInfo callback) {
    if (LivingEntityHooks.shouldRepositionDismount((LivingEntity) (Object) this, mount)) {
      callback.cancel();
    }
  }

  @Redirect(
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/item/ItemStack;getBreakingSound()Lnet/minecraft/sounds/SoundEvent;"),
      method = "breakItem")
  private SoundEvent blue_skies$breakSoundModifier(ItemStack stack) {
    return stack.getItem() instanceof IFalsiteItem && IFalsiteItem.getFalsiteUses(stack) > 0
        ? SkiesSounds.ITEM_FALSITE_BREAK
        : stack.getBreakingSound();
  }
}
