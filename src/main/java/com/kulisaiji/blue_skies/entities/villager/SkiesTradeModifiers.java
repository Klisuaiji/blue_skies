package com.kulisaiji.blue_skies.entities.villager;

import com.kulisaiji.blue_skies.items.util.FoodPrepUtils;
import com.kulisaiji.blue_skies.items.util.ToolUtils;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import com.kulisaiji.blue_skies.registries.SkiesItems;
import com.kulisaiji.blue_skies.registries.SkiesVillagers;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

/** Skies Trade Modifiers entity. */
public class SkiesTradeModifiers {
  public static void replaceOffers(Villager villager) {
    boolean everbright = villager.level().dimension() == SkiesDimensions.everbrightKey();
    boolean everdawn = villager.level().dimension() == SkiesDimensions.everdawnKey();
    if ((everbright || everdawn)
        && SkiesVillagers.SKIES_TYPES.contains(villager.getVillagerData().getType())) {
      Item stick = everbright ? SkiesItems.bluebright_stick : SkiesItems.lunar_stick;
      Item strongStick = everbright ? SkiesItems.frostbright_stick : SkiesItems.maple_stick;
      VillagerProfession prof = villager.getVillagerData().getProfession();
      List<MerchantOffer> offers = villager.getOffers();
      for (int offerIndex = 0; offerIndex < offers.size(); offerIndex++) {
        MerchantOffer offer = offers.get(offerIndex);
        {
          if (prof == VillagerProfession.FARMER) {
            offer =
                replace(
                    offer, Items.WHEAT, everbright ? SkiesItems.pine_fruit : SkiesItems.scalefruit);
            offer = replace(offer, Items.POTATO, SkiesItems.winter_leaves);
            offer = replace(offer, Items.CARROT, SkiesItems.fiery_beans);
            offer = replace(offer, Items.BEETROOT, SkiesItems.solnut);
            offer = replace(offer, Items.BREAD, SkiesItems.cryo_root);
            offer =
                replace(
                    offer,
                    Items.MELON,
                    everbright ? SkiesItems.brewberry : SkiesItems.crescent_fruit);
            offer = replace(offer, Items.CAKE, SkiesBlocks.comet_berry_pie);
          } else if (prof == VillagerProfession.FISHERMAN) {
            if (everbright) {
              offer = replace(offer, Items.SALMON, SkiesItems.municipal_monkfish);
              offer = replace(offer, Items.COOKED_SALMON, SkiesItems.cooked_municipal_monkfish);
              offer = replace(offer, Items.TROPICAL_FISH, SkiesItems.grittle_flatfish);
              offer =
                  replace(offer, Items.COD_BUCKET, SkiesItems.ventium_municipal_monkfish_bucket);
            } else {
              offer = replace(offer, Items.COD, SkiesItems.charscale_moki);
              offer = replace(offer, Items.COOKED_COD, SkiesItems.cooked_charscale_moki);
              offer = replace(offer, Items.COD_BUCKET, SkiesItems.ventium_charscale_moki_bucket);
              offer = replace(offer, Items.SALMON, SkiesItems.horizofin_tunid);
              offer = replace(offer, Items.COOKED_SALMON, SkiesItems.cooked_horizofin_tunid);
            }
          } else if (prof == VillagerProfession.CARTOGRAPHER) {
            offer =
                replace(
                    offer,
                    Blocks.GLASS_PANE,
                    everbright ? SkiesBlocks.midnight_glass_pane : SkiesBlocks.crystal_glass_pane);
          } else if (prof == VillagerProfession.LIBRARIAN) {
            offer =
                replace(
                    offer,
                    Blocks.BOOKSHELF,
                    everbright ? SkiesBlocks.bluebright_bookshelf : SkiesBlocks.lunar_bookshelf);
          } else if (prof == VillagerProfession.FLETCHER) {
            offer =
                replace(
                    offer,
                    Items.STICK,
                    everbright ? SkiesItems.bluebright_stick : SkiesItems.lunar_stick);
          } else if (prof == VillagerProfession.MASON) {
            offer =
                replace(
                    offer,
                    Items.BRICK,
                    everbright ? SkiesBlocks.lunar_stonebrick : SkiesBlocks.turquoise_stonebrick);
            offer =
                replace(
                    offer, Items.GRANITE, everbright ? SkiesBlocks.taratite : SkiesBlocks.umber);
            offer =
                replace(
                    offer,
                    Items.POLISHED_GRANITE,
                    everbright ? SkiesBlocks.polished_taratite : SkiesBlocks.polished_umber);
            offer =
                replace(
                    offer,
                    Items.DIORITE,
                    everbright ? SkiesBlocks.rimestone : SkiesBlocks.cinderstone);
            offer =
                replace(
                    offer,
                    Items.POLISHED_DIORITE,
                    everbright ? SkiesBlocks.polished_taratite : SkiesBlocks.polished_cinderstone);
            offer = replace(offer, Items.ANDESITE, SkiesBlocks.brumble);
            offer = replace(offer, Items.POLISHED_ANDESITE, SkiesBlocks.polished_brumble);
            offer =
                replace(
                    offer,
                    Items.STONE,
                    everbright ? SkiesBlocks.turquoise_stone : SkiesBlocks.lunar_stone);
            offer =
                replace(
                    offer,
                    Items.CHISELED_STONE_BRICKS,
                    everbright
                        ? SkiesBlocks.chiseled_turquoise_stonebrick
                        : SkiesBlocks.chiseled_lunar_stonebrick);
          } else if (prof == VillagerProfession.BUTCHER) {
            offer = replace(offer, Items.CHICKEN, SkiesItems.monitor_tail);
            offer = replace(offer, Items.PORKCHOP, SkiesItems.venison);
            offer = replace(offer, Items.RABBIT, SkiesItems.grittle_flatfish);
            List<List<ItemLike>> recipes =
                List.of(
                    List.of(
                        SkiesItems.brewberry,
                        SkiesBlocks.midday_bayhop,
                        SkiesBlocks.midday_bayhop,
                        SkiesItems.cooked_municipal_monkfish,
                        SkiesItems.cooked_grittle_flatfish),
                    List.of(
                        SkiesItems.brewberry,
                        SkiesBlocks.camellia,
                        SkiesBlocks.camellia,
                        SkiesItems.winter_leaves,
                        SkiesItems.comet_berries),
                    List.of(
                        SkiesItems.brewberry,
                        SkiesBlocks.blaze_bud,
                        SkiesBlocks.blaze_bud,
                        SkiesBlocks.blaze_bud,
                        SkiesItems.fiery_beans),
                    List.of(
                        SkiesItems.cooked_monitor_tail,
                        SkiesItems.cooked_carabeef,
                        SkiesItems.cooked_venison,
                        SkiesItems.cooked_municipal_monkfish,
                        Items.COOKED_MUTTON));
            offer =
                replace(
                    offer,
                    Items.RABBIT_STEW,
                    FoodPrepUtils.createFoodFromItems(
                        (List<ItemLike>) Util.getRandom(recipes, villager.getRandom())),
                    2);
            offer = replace(offer, Items.COOKED_CHICKEN, SkiesItems.cooked_monitor_tail);
            offer = replace(offer, Items.PORKCHOP, SkiesItems.cooked_venison);
            offer = replace(offer, Items.BEEF, SkiesItems.carabeef);
            offer = replace(offer, Items.SWEET_BERRIES, SkiesItems.brewberry);
          } else if (prof == VillagerProfession.SHEPHERD) {
            offer = replace(offer, Items.SHEARS, SkiesItems.ventium_shears);
          } else if (prof == VillagerProfession.ARMORER) {
            offer =
                replace(
                    offer,
                    Items.COAL,
                    (ItemLike)
                        (everbright ? SkiesBlocks.snowcap_mushroom : SkiesBlocks.sunstone_crystal));
            offer =
                replace(
                    offer,
                    Items.IRON_INGOT,
                    everbright ? SkiesItems.ventium_ingot : SkiesItems.horizonite_ingot);
            offer = replace(offer, Items.DIAMOND, SkiesItems.diopside_gem);
            offer = replace(offer, Items.LAVA_BUCKET, SkiesItems.ventium_lava_bucket);
            offer = replace(offer, Items.IRON_HELMET, SkiesItems.aquite_helmet);
            offer = replace(offer, Items.IRON_CHESTPLATE, SkiesItems.aquite_chestplate);
            offer = replace(offer, Items.IRON_LEGGINGS, SkiesItems.aquite_leggings);
            offer = replace(offer, Items.IRON_BOOTS, SkiesItems.aquite_boots);
            offer = replace(offer, Items.SHIELD, SkiesItems.moonstone_shield);
            offer = replace(offer, Items.DIAMOND_HELMET, SkiesItems.diopside_helmet);
            offer = replace(offer, Items.DIAMOND_CHESTPLATE, SkiesItems.diopside_chestplate);
            offer = replace(offer, Items.DIAMOND_LEGGINGS, SkiesItems.diopside_leggings);
            offer = replace(offer, Items.DIAMOND_BOOTS, SkiesItems.diopside_boots);
          } else if (prof == VillagerProfession.WEAPONSMITH) {
            offer =
                replace(
                    offer,
                    Items.COAL,
                    (ItemLike)
                        (everbright ? SkiesBlocks.snowcap_mushroom : SkiesBlocks.sunstone_crystal));
            offer = replace(offer, Items.IRON_INGOT, SkiesItems.aquite);
            offer = replace(offer, Items.DIAMOND, SkiesItems.charoite);
            offer =
                replace(
                    offer,
                    Items.IRON_SWORD,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.aquite_sword), stick));
            offer =
                replace(
                    offer,
                    Items.IRON_AXE,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.aquite_axe), stick));
            offer =
                replace(
                    offer,
                    Items.DIAMOND_SWORD,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.charoite_sword), stick));
            offer =
                replace(
                    offer,
                    Items.DIAMOND_AXE,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.charoite_axe), stick));
          } else if (prof == VillagerProfession.TOOLSMITH) {
            offer =
                replace(
                    offer,
                    Items.COAL,
                    (ItemLike)
                        (everbright ? SkiesBlocks.snowcap_mushroom : SkiesBlocks.sunstone_crystal));
            offer = replace(offer, Items.IRON_INGOT, SkiesItems.aquite);
            offer = replace(offer, Items.DIAMOND, SkiesItems.diopside_gem);
            offer =
                replace(
                    offer,
                    Items.STONE_SWORD,
                    ToolUtils.setStickType(
                        new ItemStack(
                            everbright
                                ? SkiesItems.turquoise_stone_sword
                                : SkiesItems.lunar_stone_sword),
                        strongStick));
            offer =
                replace(
                    offer,
                    Items.STONE_PICKAXE,
                    ToolUtils.setStickType(
                        new ItemStack(
                            everbright
                                ? SkiesItems.turquoise_stone_pickaxe
                                : SkiesItems.lunar_stone_pickaxe),
                        strongStick));
            offer =
                replace(
                    offer,
                    Items.STONE_AXE,
                    ToolUtils.setStickType(
                        new ItemStack(
                            everbright
                                ? SkiesItems.turquoise_stone_axe
                                : SkiesItems.lunar_stone_axe),
                        strongStick));
            offer =
                replace(
                    offer,
                    Items.STONE_SHOVEL,
                    ToolUtils.setStickType(
                        new ItemStack(
                            everbright
                                ? SkiesItems.turquoise_stone_shovel
                                : SkiesItems.lunar_stone_shovel),
                        strongStick));
            offer =
                replace(
                    offer,
                    Items.STONE_HOE,
                    ToolUtils.setStickType(
                        new ItemStack(
                            everbright
                                ? SkiesItems.turquoise_stone_hoe
                                : SkiesItems.lunar_stone_hoe),
                        strongStick));
            offer =
                replace(
                    offer,
                    Items.IRON_AXE,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.aquite_axe), strongStick));
            offer =
                replace(
                    offer,
                    Items.IRON_SHOVEL,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.aquite_shovel), strongStick));
            offer =
                replace(
                    offer,
                    Items.IRON_PICKAXE,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.aquite_pickaxe), strongStick));
            offer =
                replace(
                    offer,
                    Items.DIAMOND_HOE,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.diopside_hoe), strongStick));
            offer =
                replace(
                    offer,
                    Items.DIAMOND_AXE,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.diopside_axe), strongStick));
            offer =
                replace(
                    offer,
                    Items.DIAMOND_SHOVEL,
                    ToolUtils.setStickType(new ItemStack(SkiesItems.diopside_shovel), strongStick));
            offer =
                replace(
                    offer,
                    Items.DIAMOND_PICKAXE,
                    ToolUtils.setStickType(
                        new ItemStack(SkiesItems.diopside_pickaxe), strongStick));
          }
        }

        offers.set(offerIndex, offer);
      }
    }
  }

  private static MerchantOffer replace(MerchantOffer offer, ItemLike oldItem, ItemLike newItem) {
    return replace(offer, oldItem.asItem(), new ItemStack(newItem), 0);
  }

  private static MerchantOffer replace(
      MerchantOffer offer, ItemLike oldItem, ItemLike newItem, int aCostMod) {
    return replace(offer, oldItem.asItem(), new ItemStack(newItem), aCostMod);
  }

  private static MerchantOffer replace(MerchantOffer offer, ItemLike oldItem, ItemStack newItem) {
    return replace(offer, oldItem.asItem(), newItem, 0);
  }

  private static MerchantOffer replace(
      MerchantOffer offer, ItemLike oldItem, ItemStack newItem, int aCostMod) {
    ItemCost baseCostA = offer.getItemCostA();
    ItemStack costA = offer.getCostA();
    ItemCost newBaseCostA = baseCostA;
    if (!costA.isEmpty()) {
      if (costA.getItem() == oldItem.asItem()) {
        newItem.setCount(costA.getCount() + aCostMod);
        newBaseCostA = new ItemCost((ItemLike) newItem.getItem(), newItem.getCount());
      } else if (aCostMod > 0) {
        newBaseCostA =
            new ItemCost(baseCostA.item(), costA.getCount() + aCostMod, baseCostA.components());
      }
    }

    ItemStack costB = offer.getCostB();
    Optional<ItemCost> newCostB = offer.getItemCostB();
    if (!costB.isEmpty() && costB.getItem() == oldItem.asItem()) {
      newItem.setCount(costB.getCount());
      newCostB = Optional.of(new ItemCost((ItemLike) newItem.getItem(), newItem.getCount()));
    }

    ItemStack result = offer.getResult();
    ItemStack newResult = result;
    if (!result.isEmpty() && result.getItem() == oldItem.asItem()) {
      newItem.setCount(result.getCount());
      newResult = newItem;
      for (var entry : result.getEnchantments().entrySet()) {
        newResult.enchant(entry.getKey(), entry.getIntValue());
      }
    }

    return new MerchantOffer(
        newBaseCostA,
        newCostB,
        newResult,
        offer.getUses(),
        offer.getMaxUses(),
        offer.getXp(),
        offer.getPriceMultiplier(),
        offer.getDemand());
  }
}
