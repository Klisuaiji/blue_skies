package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.entities.hostile.ArmoredFrostSpiritEntity;
import com.kulisaiji.blue_skies.entities.hostile.StoneletEntity;
import com.kulisaiji.blue_skies.entities.hostile.boss.StarlitCrusherEntity;
import com.kulisaiji.blue_skies.entities.hostile.boss.summons.ent.EntWallEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets axes and pickaxes damage the Blue Skies bosses and constructs that ignore them normally.
 *
 * <p>1.21.1 keeps {@code DiggerItem#hurtEnemy(ItemStack, LivingEntity, LivingEntity)}, so the
 * injection point is unchanged.
 */
@Mixin(value = DiggerItem.class, remap = false)
/** Applies Blue Skies tool behaviour tweaks to the vanilla digger item implementations. */
public class DiggerItemMixin {
  @Inject(
      at = @At("HEAD"),
      method =
          "hurtEnemy(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",
      cancellable = true)
  private void hurtEnemy(
      ItemStack stack,
      LivingEntity target,
      LivingEntity attacker,
      CallbackInfoReturnable<Boolean> callback) {
    if (stack.getItem() instanceof AxeItem
            && (target instanceof StarlitCrusherEntity || target instanceof EntWallEntity)
        || stack.getItem() instanceof PickaxeItem
            && (target instanceof ArmoredFrostSpiritEntity || target instanceof StoneletEntity)) {
      // 1.21.1 removed Entity#broadcastBreakEvent; the EquipmentSlot overload of
      // hurtAndBreak now performs the break animation through onEquippedItemBroken.
      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
      callback.setReturnValue(true);
    }
  }
}
