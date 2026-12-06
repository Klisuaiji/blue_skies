package com.kulisaiji.blue_skies.asm_hooks;

import com.kulisaiji.blue_skies.BlueSkiesGameRules;
import com.kulisaiji.blue_skies.blocks.misc.SkyWebbingBlock;
import com.kulisaiji.blue_skies.capability.SkiesPlayer;
import com.kulisaiji.blue_skies.compat.*;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesEntityTags;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import com.kulisaiji.blue_skies.registries.SkiesItems;
import com.kulisaiji.blue_skies.util.EntityUtil;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Player related behaviour hooks called from {@code PlayerEntityMixin}.
 *
 * <p>Blue Skies locks progression behind the Everbright / Everdawn: until the player has finished the
 * corresponding progression step, "overpowered" vanilla tools barely scratch blocks inside the sky
 * dimensions, and the player cannot jump off a boss mount. Those rules used to live inside patched
 * {@code Player} methods; they are collected here as plain static helpers so the mixin only has to
 * forward the call.
 */
public class PlayerHooks {
  /** Cache of items already classified as "nerfed" or not, to keep the hot path allocation free. */
  private static final Set<Item> NERFED_ITEMS_CACHE = new HashSet<>();

  /**
   * Item name suffixes that count as "overpowered" when they are not tiered items. Vanilla does not
   * expose tool classes for modded tools, so name matching is the only portable signal.
   */
  private static final String[] NERFABLE_ITEM_NAMES =
      new String[] {
        "axe",
        "pickaxe",
        "shovel",
        "hoe",
        "hammer",
        "mattock",
        "pickadze",
        "excavator",
        "kama",
        "scythe",
        "sword",
        "dagger",
        "cleaver",
        "rapier",
        "saber",
        "scabbard",
        "scimitar",
        "shortsword",
        "greatsword",
        "katana",
        "spear"
      };

  /**
   * @return {@code true} when the player is riding a boss and must not be able to dismount it
   */
  public static boolean cannotDismount(Player player) {
    return player.isPassenger() && player.getRootVehicle().getType().is(SkiesEntityTags.BOSSES);
  }

  /**
   * Adjusts block breaking speed inside the sky dimensions.
   *
   * <p>Vanilla webs are harvested instantly with the mod's shears; everything else falls under the
   * progression rule described in the class javadoc.
   *
   * @param speed the speed the game computed
   * @return the speed that should actually be used
   */
  public static float modifyBreakSpeed(float speed, BlockState state, BlockPos pos, Player player) {
    Block block = state.getBlock();
    Item item = player.getMainHandItem().getItem();
    if (item != null && pos != null) {
      if (webHarvestCheck(block, item)) {
        return 15.0F;
      }

      // Game rules override the static config so the switches can be flipped live with
      // /gamerule blue_skies.<name>. Individual tool families can be whitelisted independently.
      if (BlueSkiesGameRules.allowOtherTools(player.level().getGameRules())
          || isToolAllowedByCategory(player)) {
        return speed;
      }

      if (SkiesDimensions.inSkyDimension(player) && isNerfableTool(player.getMainHandItem(), state)) {
        return SkiesPlayer.getIfPresent(
            player,
            skyPlayer -> {
              if (!EntityUtil.hasPlayerCompletedProgression(skyPlayer)) {
                player.displayClientMessage(
                    Component.translatable("gui.blue_skies.tooltip.invalid_tool"), true);
                // 0.999 keeps the break from finishing while still playing the breaking animation.
                return 0.999F;
              }
              return speed;
            },
            () -> speed);
      }
    }

    return speed;
  }

  /**
   * Individual tool families can be permitted even when the global "allow other tools" rule is off.
   * A pickaxe from another dimension/mod is allowed by {@code allowOtherDimensionPickaxes}; swords
   * and axes are controlled by their own rules. The mod's own tools are always fine (handled
   * elsewhere by namespace).
   */
  private static boolean isToolAllowedByCategory(Player player) {
    ItemStack stack = player.getMainHandItem();
    if (stack == null || stack.isEmpty()) {
      return false;
    }

    Item item = stack.getItem();
    ResourceLocation name = BuiltInRegistries.ITEM.getKey(item);
    // Only non-Blue-Skies tools need a category override.
    if (name == null || "blue_skies".equals(name.getNamespace())) {
      return false;
    }

    GameRules rules = player.level().getGameRules();
    String path = name.getPath();

    if (item instanceof net.minecraft.world.item.AxeItem
        || path.endsWith("_axe") || path.endsWith("axe")) {
      return BlueSkiesGameRules.allowAxes(rules);
    }
    if (item instanceof net.minecraft.world.item.SwordItem
        || path.endsWith("_sword") || path.endsWith("sword")) {
      return BlueSkiesGameRules.allowSwords(rules);
    }
    if (item instanceof net.minecraft.world.item.PickaxeItem
        || path.endsWith("_pickaxe") || path.endsWith("pickaxe")) {
      return BlueSkiesGameRules.allowOtherDimensionPickaxes(rules);
    }
    return false;
  }

  /**
   * @return {@code true} when the stack is a tool that the progression rule should weaken
   */
  public static synchronized boolean isNerfableTool(ItemStack stack, BlockState state) {
    if (stack == null) {
      return false;
    }

    if (NERFED_ITEMS_CACHE.size() > 100) {
      NERFED_ITEMS_CACHE.clear();
    }

    Item item = stack.getItem();
    ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(item);

    // The mod's own equipment is never nerfed; it is what the progression unlocks.
    if (registryName != null && "blue_skies".equals(registryName.getNamespace())) {
      return false;
    }

    if (registryName == null) {
      return true;
    }

    if (!NERFED_ITEMS_CACHE.contains(item)) {
      tryAddToNerfedCache(item, registryName);
    }

    return NERFED_ITEMS_CACHE.contains(item)
        && (state == null || stack.isCorrectToolForDrops(state));
  }

  /**
   * Classifies an item once and remembers the result in {@link #NERFED_ITEMS_CACHE}.
   *
   * <p>Tiered items are judged by their tier (wood, stone and gold stay usable), everything else by
   * its registry name.
   */
  private static void tryAddToNerfedCache(Item item, ResourceLocation registryName) {
    if (item instanceof TieredItem tiered) {
      Tier tier = tiered.getTier();
      if (tier != Tiers.WOOD && tier != Tiers.STONE && tier != Tiers.GOLD) {
        NERFED_ITEMS_CACHE.add(item);
      }
      return;
    }

    String name = registryName.getPath();
    for (String nerfedName : NERFABLE_ITEM_NAMES) {
      if (name.equals(nerfedName) || name.endsWith(nerfedName)) {
        NERFED_ITEMS_CACHE.add(item);
        return;
      }
    }
  }

  /**
   * @return {@code true} when breaking the given state is penalised for this player
   */
  public static boolean isBreakingNerfed(Item item, Player player, BlockState state) {
    return item != null
        && SkiesDimensions.inSkyDimension(player)
        && isNerfableTool(player.getMainHandItem(), state)
        && !state.is(Tiers.WOOD.getIncorrectBlocksForDrops());
  }

  /**
   * @return {@code true} when the block is a web that the held item should be able to harvest
   */
  public static boolean webHarvestCheck(Block block, Item item) {
    if (block instanceof WebBlock && item == SkiesItems.ventium_shears) {
      return true;
    }

    return block instanceof SkyWebbingBlock
        && new ItemStack(item).isCorrectToolForDrops(Blocks.COBWEB.defaultBlockState());
  }
}
