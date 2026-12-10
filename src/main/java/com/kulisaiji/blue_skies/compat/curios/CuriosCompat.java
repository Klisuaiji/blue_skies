package com.kulisaiji.blue_skies.compat.curios;

import com.kulisaiji.blue_skies.items.arcs.IArcItem;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * Runtime-safe entry point for Curios integration.
 *
 * <p>This class intentionally does not reference any Curios type. Curios classes only live in
 * {@link CuriosBridge}, which is loaded when Curios is actually installed. Without Curios the
 * built-in ArcInventory remains the complete accessory system.
 */
public final class CuriosCompat {
  private static final boolean LOADED = ModList.get().isLoaded("curios");
  private static boolean registered = false;

  private CuriosCompat() {}

  public static boolean isLoaded() {
    return LOADED;
  }

  public static void register() {
    if (!LOADED || registered) {
      return;
    }
    CuriosBridge.register();
    registered = true;
  }

  public static boolean equip(ItemStack stack, Player player) {
    return LOADED && stack.getItem() instanceof IArcItem && CuriosBridge.equip(stack, player);
  }

  public static List<ItemStack> getEquippedArcStacks(Player player) {
    return LOADED ? CuriosBridge.getEquippedArcStacks(player) : List.of();
  }

  /** Client only: makes the belt bags show up on the player model. */
  public static void registerClientRenderers() {
    if (LOADED) {
      CuriosBridge.registerClientRenderers();
    }
  }
}
