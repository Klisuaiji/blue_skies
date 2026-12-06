package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.VillagerHooks;
import com.kulisaiji.blue_skies.entities.villager.SkiesTradeModifiers;
import com.kulisaiji.blue_skies.registries.SkiesVillagers;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds the Blue Skies villager professions, farm-seed detection and dimension-based trades.
 *
 * <p>1.21.1 keeps {@code registerBrainGoals(Brain)}, {@code hasFarmSeeds()} and {@code
 * updateTrades()}; the latter became {@code protected}, which does not change the descriptor used
 * for remapping.
 */
@Mixin(value = Villager.class, remap = false)
public class VillagerEntityMixin {
  // Villager.WANTED_ITEMS is an ImmutableSet in 1.21.1, so modded items can no longer be added to
  // it; the pickup check is answered here instead of mutating the vanilla collection.
  @Inject(at = @At("HEAD"), method = "wantsToPickUp", cancellable = true)
  private void blue_skies$registerModdedPickupItem(
      ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
    if (SkiesVillagers.isPickupItem(stack.getItem())) {
      callback.setReturnValue(true);
    }
  }

  @Inject(at = @At("TAIL"), method = "registerBrainGoals")
  private void registerBrainGoals(Brain<Villager> villagerBrain, CallbackInfo callback) {
    VillagerHooks.registerBrainGoals((Villager) (Object) this, villagerBrain);
  }

  @Inject(at = @At("HEAD"), method = "hasFarmSeeds", cancellable = true)
  private void hasFarmSeeds(CallbackInfoReturnable<Boolean> callback) {
    if (VillagerHooks.hasFarmSeeds((Villager) (Object) this)) {
      callback.setReturnValue(true);
    }
  }

  @Inject(at = @At("TAIL"), method = "updateTrades", cancellable = true)
  private void updateTrades(CallbackInfo callback) {
    SkiesTradeModifiers.replaceOffers((Villager) (Object) this);
  }
}
