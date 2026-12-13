package com.kulisaiji.blue_skies.registries;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.data.providers.SkiesLootProv;
import com.kulisaiji.blue_skies.entities.villager.SkiesVillagerTrades;
import com.kulisaiji.blue_skies.lib.gel.api.registry.registrar.Registrar.Static;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * The mod's villager professions, their points of interest and their trade lists.
 */
public class SkiesVillagers {

  public static final Lazy<VillagerProfession> STARGAZER =
      createProfession(
          "stargazer",
          SkiesPoiTypes.STAR_EMITTER,
          ImmutableSet.of(),
          ImmutableSet.of(),
          () -> SkiesSounds.ENTITY_VILLAGER_WORK_STARGAZER);
  public static final Lazy<VillagerProfession> WRANGLER =
      createProfession(
          "wrangler",
          SkiesPoiTypes.TROUGH,
          ImmutableSet.of(),
          ImmutableSet.of(),
          () -> SkiesSounds.ENTITY_VILLAGER_WORK_WRANGLER);
  public static final Lazy<VillagerProfession> SHOVELER =
      createProfession(
          "shoveler",
          SkiesPoiTypes.TOOL_BOX,
          ImmutableSet.of(),
          ImmutableSet.of(SkiesBlocks.coarse_turquoise_dirt, Blocks.SNOW),
          () -> SkiesSounds.ENTITY_VILLAGER_WORK_SHOVELER);
  public static final Lazy<VillagerProfession> NIGHTWATCHER =
      createProfession(
          "nightwatcher",
          SkiesPoiTypes.BAG_OF_SPOILS,
          ImmutableSet.of(),
          ImmutableSet.of(),
          () -> SkiesSounds.ENTITY_VILLAGER_WORK_NIGHTWATCHER);
  public static final Lazy<VillagerProfession> SUMMONER =
      createProfession(
          "summoner",
          SkiesPoiTypes.SUMMONING_TABLE,
          ImmutableSet.of(),
          ImmutableSet.of(),
          () -> SkiesSounds.ENTITY_VILLAGER_WORK_SUMMONER);
  public static final Lazy<VillagerProfession> ALCHEMIST =
      createProfession(
          "alchemist",
          SkiesPoiTypes.ALCHEMY_TABLE,
          ImmutableSet.of(),
          ImmutableSet.of(),
          () -> SkiesSounds.ENTITY_VILLAGER_WORK_ALCHEMIST);
  public static final Set<VillagerType> SKIES_TYPES = Sets.newHashSet();
  public static VillagerType CALMING_SKIES;
  public static VillagerType BRIGHTLANDS;
  public static VillagerType SLUSHLANDS;
  public static VillagerType UNORTHODOX_VALLEY;
  public static VillagerType SHADED_WOODLANDS;
  public static VillagerType CRYSTAL_DUNES;
  public static VillagerType SUNSET_MAPLE_FOREST;

  public static void init(RegisterEvent event) {
    registerProf(event, "stargazer", STARGAZER);
    registerProf(event, "wrangler", WRANGLER);
    registerProf(event, "shoveler", SHOVELER);
    registerProf(event, "nightwatcher", NIGHTWATCHER);
    registerProf(event, "summoner", SUMMONER);
    registerProf(event, "alchemist", ALCHEMIST);
    registerTrades(STARGAZER, SkiesVillagerTrades.STARGAZER_OFFERS);
    registerTrades(WRANGLER, SkiesVillagerTrades.WRANGLER_OFFERS);
    registerTrades(SHOVELER, SkiesVillagerTrades.SHOVELER_OFFERS);
    registerTrades(NIGHTWATCHER, SkiesVillagerTrades.NIGHTWATCHER_OFFERS);
    registerTrades(SUMMONER, SkiesVillagerTrades.SUMMONER_OFFERS);
    registerTrades(ALCHEMIST, SkiesVillagerTrades.ALCHEMIST_OFFERS);
    // Restore the gift tables the original mod registers for its professions. Pickpocketing a
    // Bag of Spoils looks these up; without them mod villagers only yielded generic fallback
    // items, which reads as "the bag steals nothing".
    registerGifts(STARGAZER, SkiesLootProv.STARGAZER_GIFTS);
    registerGifts(WRANGLER, SkiesLootProv.WRANGLER_GIFTS);
    registerGifts(SHOVELER, SkiesLootProv.SHOVELER_GIFTS);
    registerGifts(SUMMONER, SkiesLootProv.SUMMONER_GIFTS);
    registerGifts(ALCHEMIST, SkiesLootProv.ALCHEMIST_GIFTS);
    initFoodItem(SkiesItems.solnut, 1);
    initFoodItem(SkiesItems.cryo_root, 1);
    initItemPickup(SkiesItems.winter_leaf_seeds);
    initFoodItem(SkiesItems.winter_leaves, 2);
    initItemPickup(SkiesItems.pine_fruit_seeds);
    initFoodItem(SkiesItems.pine_fruit, 2);
    initItemPickup(SkiesItems.fiery_bean_seeds);
    initFoodItem(SkiesItems.fiery_beans, 1);
    initItemPickup(SkiesItems.scalefruit_seeds);
    initFoodItem(SkiesItems.scalefruit, 2);
  }

  private static void registerProf(
      RegisterEvent event, String name, Lazy<VillagerProfession> prof) {
    event.register(Registries.VILLAGER_PROFESSION, BlueSkies.locate(name), prof);
  }

  public static void initVillagerTypes() {
    BlueSkies.LOGGER.debug("Registering villager types: " + VillagerTrades.TRADES.size());
    CALMING_SKIES = registerType("calming_skies");
    BRIGHTLANDS = registerType("brightlands");
    SLUSHLANDS = registerType("slushlands");
    UNORTHODOX_VALLEY = registerType("unorthodox_valley");
    SHADED_WOODLANDS = registerType("shaded_woodlands");
    CRYSTAL_DUNES = registerType("crystal_dunes");
    SUNSET_MAPLE_FOREST = registerType("sunset_maple_forest");
  }

  /** Profession -> loot table used when pickpocketing a mod villager with a Bag of Spoils. */
  private static final Map<VillagerProfession, ResourceLocation> GIFT_TABLES = new HashMap<>();

  public static void registerTrades(
      Lazy<VillagerProfession> prof, Int2ObjectMap<ItemListing[]> tradeMap) {
    VillagerTrades.TRADES.put((VillagerProfession) prof.get(), tradeMap);
  }

  public static void registerGifts(Lazy<VillagerProfession> prof, ResourceLocation giftTable) {
    GIFT_TABLES.put(prof.get(), giftTable);
  }

  /** @return the gift loot table for a mod profession, or {@code null} for vanilla professions */
  public static ResourceLocation getGiftTable(VillagerProfession profession) {
    return GIFT_TABLES.get(profession);
  }

  public static VillagerType registerType(String key) {
    VillagerType type =
        (VillagerType)
            Registry.register(
                BuiltInRegistries.VILLAGER_TYPE, BlueSkies.locate(key), new VillagerType(key));
    SKIES_TYPES.add(type);
    return type;
  }

  public static Lazy<VillagerProfession> createProfession(
      String name,
      Static<PoiType> pointOfInterest,
      ImmutableSet<Item> specificItems,
      ImmutableSet<Block> relatedWorldBlocks,
      Supplier<SoundEvent> sound) {
    return Lazy.of(
        () ->
            new VillagerProfession(
                name,
                p -> p.is(pointOfInterest.getKey()),
                p -> p.is(pointOfInterest.getKey()),
                specificItems,
                relatedWorldBlocks,
                sound.get()));
  }

  // Modded foods and seeds are added to the vanilla pickup set by VillagerEntityMixin.
  private static final Set<Item> PICKUP_ITEMS = Sets.newHashSet();

  public static boolean isPickupItem(Item item) {
    return PICKUP_ITEMS.contains(item);
  }

  static void initItemPickup(Item item) {
    PICKUP_ITEMS.add(item);
  }

  static void initFoodItem(Item item, int efficiency) {
    // 1.21.1 builds FOOD_POINTS with ImmutableMap.builder(), so register modded
    // foods against a mutable copy the first time one is added.
    try {
      Villager.FOOD_POINTS.put(item, efficiency);
    } catch (UnsupportedOperationException e) {
      Villager.FOOD_POINTS = Maps.newHashMap(Villager.FOOD_POINTS);
      Villager.FOOD_POINTS.put(item, efficiency);
    }

    initItemPickup(item);
  }
}
