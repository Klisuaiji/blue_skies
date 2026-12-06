package com.kulisaiji.blue_skies.block_entity;

import net.minecraft.world.entity.player.Player;

/** Marker for block entities that release recipes to the player when first opened. */
public interface IRecipeUnlocker {
  void unlockRecipes(Player var1);
}
