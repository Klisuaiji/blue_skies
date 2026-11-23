package com.legacy.blue_skies.mixin;

import com.legacy.blue_skies.entities.villager.SkiesTradeModifiers;
import com.legacy.blue_skies.asm_hooks.VillagerHooks;
import com.legacy.blue_skies.registries.SkiesVillagers;
import net.minecraft.world.entity.ai.Brain;
import java.util.Set;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds the Blue Skies villager professions, farm-seed detection and dimension-based trades.
 *
 * <p>1.21.1 keeps {@code registerBrainGoals(Brain)}, {@code hasFarmSeeds()} and
 * {@code updateTrades()}; the latter became {@code protected}, which does not change the
 * descriptor used for remapping.
 */
@Mixin(value = Villager.class, remap = false)
public class VillagerEntityMixin {
   @Shadow @Final private static Set<Item> WANTED_ITEMS;

   @Inject(at = @At("HEAD"), method = "wantsToPickUp")
   private void blue_skies$registerModdedPickupItem(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
      Item item = stack.getItem();
      if (SkiesVillagers.isPickupItem(item)) {
         WANTED_ITEMS.add(item);
      }
   }

   @Inject(at = @At("TAIL"), method = "registerBrainGoals")
   private void registerBrainGoals(Brain<Villager> villagerBrain, CallbackInfo callback) {
      VillagerHooks.registerBrainGoals((Villager)(Object)this, villagerBrain);
   }

   @Inject(at = @At("HEAD"), method = "hasFarmSeeds", cancellable = true)
   private void hasFarmSeeds(CallbackInfoReturnable<Boolean> callback) {
      if (VillagerHooks.hasFarmSeeds((Villager)(Object)this)) {
         callback.setReturnValue(true);
      }
   }

   @Inject(at = @At("TAIL"), method = "updateTrades", cancellable = true)
   private void updateTrades(CallbackInfo callback) {
      SkiesTradeModifiers.replaceOffers((Villager)(Object)this);
   }
}
