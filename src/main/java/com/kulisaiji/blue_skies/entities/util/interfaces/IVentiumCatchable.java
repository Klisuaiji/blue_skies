package com.kulisaiji.blue_skies.entities.util.interfaces;

import net.minecraft.world.item.ItemStack;

/** I Ventium Catchable entity. */
public interface IVentiumCatchable {
  void setFromVentiumBucket(boolean var1);

  ItemStack getVentiumBucket();
}
