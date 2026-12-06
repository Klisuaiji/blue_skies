package com.kulisaiji.blue_skies.blocks.util;

import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Map Colors block. */
public class MapColors {
  private static final Map<Block, MapColor> OVERRIDES = new IdentityHashMap<>();

  public static void init() {
    OVERRIDES.clear();
    MapColor turquoiseFoliage = MapColor.COLOR_LIGHT_BLUE;
    register(SkiesBlocks.tall_turquoise_grass, turquoiseFoliage);
    register(SkiesBlocks.short_turquoise_grass, turquoiseFoliage);
    register(SkiesBlocks.turquoise_grass_block, turquoiseFoliage);
    register(SkiesBlocks.chillweed, turquoiseFoliage);
    register(SkiesBlocks.brittlebush, turquoiseFoliage);
    register(SkiesBlocks.turquoise_dirt, MapColor.COLOR_LIGHT_BLUE);
    register(SkiesBlocks.coarse_turquoise_dirt, MapColor.COLOR_LIGHT_BLUE);
    register(SkiesBlocks.brewberry_bush, MapColor.TERRACOTTA_RED);
    register(SkiesBlocks.briskbloom, turquoiseFoliage);
    register(SkiesBlocks.snowcap_mushroom_block, MapColor.TERRACOTTA_LIGHT_BLUE);
    register(SkiesBlocks.snowcap_mushroom_stem, MapColor.QUARTZ);
    register(SkiesBlocks.polar_posy, turquoiseFoliage);
    register(SkiesBlocks.frose, turquoiseFoliage);
    register(SkiesBlocks.camellia, turquoiseFoliage);
    register(SkiesBlocks.snowbloom, turquoiseFoliage);
    MapColor lunarFoliage = MapColor.COLOR_PURPLE;
    register(SkiesBlocks.tall_lunar_grass, lunarFoliage);
    register(SkiesBlocks.short_lunar_grass, lunarFoliage);
    register(SkiesBlocks.lunar_grass_block, lunarFoliage);
    register(SkiesBlocks.muckweed, lunarFoliage);
    register(SkiesBlocks.lucentroot, MapColor.COLOR_YELLOW);
    register(SkiesBlocks.lunar_dirt, MapColor.COLOR_GRAY);
    register(SkiesBlocks.coarse_lunar_dirt, MapColor.COLOR_GRAY);
    register(SkiesBlocks.crystallized_grass, lunarFoliage);
    register(SkiesBlocks.moonlit_bloom, lunarFoliage);
    register(SkiesBlocks.nightcress, lunarFoliage);
    register(SkiesBlocks.crystal_flower, lunarFoliage);
    register(SkiesBlocks.flare_floret, lunarFoliage);
    register(SkiesBlocks.blaze_bud, lunarFoliage);
    register(SkiesBlocks.short_comet_grass, MapColor.COLOR_PINK);
    register(SkiesBlocks.turquoise_comet_grass_block, MapColor.COLOR_PINK);
    register(SkiesBlocks.lunar_comet_grass_block, MapColor.COLOR_PINK);
    register(SkiesBlocks.blush_blossom, MapColor.COLOR_PINK);
    register(SkiesBlocks.bluebright_leaves, MapColor.COLOR_BLUE);
    register(SkiesBlocks.starlit_leaves, MapColor.ICE);
    register(SkiesBlocks.frostbright_leaves, MapColor.SNOW);
    register(SkiesBlocks.lunar_leaves, MapColor.TERRACOTTA_PURPLE);
    register(SkiesBlocks.dusk_leaves, MapColor.COLOR_PINK);
    register(SkiesBlocks.maple_leaves, MapColor.TERRACOTTA_ORANGE);
    register(SkiesBlocks.comet_leaves, MapColor.TERRACOTTA_PINK);
    register(SkiesBlocks.crescent_fruit_leaves, MapColor.TERRACOTTA_PURPLE);
    register(SkiesBlocks.turquoise_stone, MapColor.TERRACOTTA_LIGHT_BLUE);
    register(SkiesBlocks.turquoise_cobblestone, MapColor.TERRACOTTA_LIGHT_BLUE);
    register(SkiesBlocks.turquoise_stonebrick, MapColor.TERRACOTTA_LIGHT_BLUE);
    register(SkiesBlocks.lunar_stone, MapColor.TERRACOTTA_BLACK);
    register(SkiesBlocks.lunar_cobblestone, MapColor.TERRACOTTA_BLACK);
    register(SkiesBlocks.lunar_stonebrick, MapColor.TERRACOTTA_BLACK);
    register(SkiesBlocks.midnight_sand, MapColor.COLOR_GRAY);
    register(SkiesBlocks.midnight_sandstone, MapColor.COLOR_GRAY);
    register(SkiesBlocks.crystal_sand, MapColor.QUARTZ);
    register(SkiesBlocks.crystal_sandstone, MapColor.QUARTZ);
    MapColor nature = MapColor.WARPED_STEM;
    MapColor glowingN = MapColor.COLOR_YELLOW;
    register(SkiesBlocks.nature_stone, nature);
    register(SkiesBlocks.nature_stonebrick, nature);
    register(SkiesBlocks.nature_stone_slab, nature);
    register(SkiesBlocks.nature_stonebrick_slab, nature);
    register(SkiesBlocks.nature_stone_stairs, nature);
    register(SkiesBlocks.nature_stonebrick_stairs, nature);
    register(SkiesBlocks.glowing_nature_stone, glowingN);
    register(SkiesBlocks.glowing_nature_stonebrick, glowingN);
    register(SkiesBlocks.glowing_nature_stone_stairs, glowingN);
    register(SkiesBlocks.glowing_nature_stonebrick_stairs, glowingN);
    register(SkiesBlocks.glowing_nature_stone_slab, glowingN);
    register(SkiesBlocks.glowing_nature_stonebrick_slab, glowingN);
    MapColor poison = MapColor.TERRACOTTA_PURPLE;
    MapColor glowingP = MapColor.COLOR_PINK;
    register(SkiesBlocks.poison_stone, poison);
    register(SkiesBlocks.poison_stonebrick, poison);
    register(SkiesBlocks.poison_stone_slab, poison);
    register(SkiesBlocks.poison_stonebrick_slab, poison);
    register(SkiesBlocks.poison_stone_stairs, poison);
    register(SkiesBlocks.poison_stonebrick_stairs, poison);
    register(SkiesBlocks.glowing_poison_stone, glowingP);
    register(SkiesBlocks.glowing_poison_stone_stairs, glowingP);
    register(SkiesBlocks.glowing_poison_stone_slab, glowingP);
    MapColor bluebright = MapColor.COLOR_BLUE;
    register(SkiesBlocks.bluebright_log, MapColor.TERRACOTTA_BLUE);
    register(SkiesBlocks.bluebright_wood, MapColor.TERRACOTTA_BLUE);
    register(SkiesBlocks.stripped_bluebright_log, bluebright);
    register(SkiesBlocks.stripped_bluebright_wood, bluebright);
    register(SkiesBlocks.bluebright_planks, bluebright);
    register(SkiesBlocks.bluebright_slab, bluebright);
    register(SkiesBlocks.bluebright_stairs, bluebright);
    register(SkiesBlocks.bluebright_fence, bluebright);
    register(SkiesBlocks.bluebright_fence_gate, bluebright);
    register(SkiesBlocks.bluebright_bookshelf, bluebright);
    register(SkiesBlocks.bluebright_door, bluebright);
    register(SkiesBlocks.bluebright_trapdoor, bluebright);
    register(SkiesBlocks.bluebright_ladder, bluebright);
    MapColor starlit = MapColor.CLAY;
    register(SkiesBlocks.starlit_log, MapColor.CLAY);
    register(SkiesBlocks.starlit_wood, MapColor.CLAY);
    register(SkiesBlocks.stripped_starlit_log, starlit);
    register(SkiesBlocks.stripped_starlit_wood, starlit);
    register(SkiesBlocks.starlit_planks, starlit);
    register(SkiesBlocks.starlit_slab, starlit);
    register(SkiesBlocks.starlit_stairs, starlit);
    register(SkiesBlocks.starlit_fence, starlit);
    register(SkiesBlocks.starlit_fence_gate, starlit);
    register(SkiesBlocks.starlit_bookshelf, starlit);
    register(SkiesBlocks.starlit_door, starlit);
    register(SkiesBlocks.starlit_trapdoor, starlit);
    register(SkiesBlocks.starlit_ladder, starlit);
    MapColor frostbright = MapColor.COLOR_BROWN;
    register(SkiesBlocks.frostbright_log, frostbright);
    register(SkiesBlocks.frostbright_wood, frostbright);
    register(SkiesBlocks.stripped_frostbright_log, frostbright);
    register(SkiesBlocks.stripped_frostbright_wood, frostbright);
    register(SkiesBlocks.frostbright_planks, frostbright);
    register(SkiesBlocks.frostbright_slab, frostbright);
    register(SkiesBlocks.frostbright_stairs, frostbright);
    register(SkiesBlocks.frostbright_fence, frostbright);
    register(SkiesBlocks.frostbright_fence_gate, frostbright);
    register(SkiesBlocks.frostbright_bookshelf, frostbright);
    register(SkiesBlocks.frostbright_door, frostbright);
    register(SkiesBlocks.frostbright_trapdoor, frostbright);
    register(SkiesBlocks.frostbright_ladder, frostbright);
    MapColor lunar = MapColor.COLOR_PURPLE;
    register(SkiesBlocks.lunar_log, MapColor.TERRACOTTA_PURPLE);
    register(SkiesBlocks.lunar_wood, MapColor.TERRACOTTA_PURPLE);
    register(SkiesBlocks.stripped_lunar_log, lunar);
    register(SkiesBlocks.stripped_lunar_wood, lunar);
    register(SkiesBlocks.lunar_planks, lunar);
    register(SkiesBlocks.lunar_slab, lunar);
    register(SkiesBlocks.lunar_stairs, lunar);
    register(SkiesBlocks.lunar_fence, lunar);
    register(SkiesBlocks.lunar_fence_gate, lunar);
    register(SkiesBlocks.lunar_bookshelf, lunar);
    register(SkiesBlocks.lunar_door, lunar);
    register(SkiesBlocks.lunar_trapdoor, lunar);
    register(SkiesBlocks.lunar_ladder, lunar);
    register(SkiesBlocks.dusk_log, MapColor.TERRACOTTA_PINK);
    register(SkiesBlocks.dusk_wood, MapColor.TERRACOTTA_PINK);
    register(SkiesBlocks.stripped_dusk_log, lunar);
    register(SkiesBlocks.stripped_dusk_wood, lunar);
    register(SkiesBlocks.dusk_planks, lunar);
    register(SkiesBlocks.dusk_slab, lunar);
    register(SkiesBlocks.dusk_stairs, lunar);
    register(SkiesBlocks.dusk_fence, lunar);
    register(SkiesBlocks.dusk_fence_gate, lunar);
    register(SkiesBlocks.dusk_bookshelf, lunar);
    register(SkiesBlocks.dusk_door, lunar);
    register(SkiesBlocks.dusk_trapdoor, lunar);
    register(SkiesBlocks.dusk_ladder, lunar);
    MapColor maple = MapColor.TERRACOTTA_ORANGE;
    register(SkiesBlocks.maple_log, MapColor.COLOR_BROWN);
    register(SkiesBlocks.maple_wood, MapColor.COLOR_BROWN);
    register(SkiesBlocks.stripped_maple_log, maple);
    register(SkiesBlocks.stripped_maple_wood, maple);
    register(SkiesBlocks.maple_planks, maple);
    register(SkiesBlocks.maple_slab, maple);
    register(SkiesBlocks.maple_stairs, maple);
    register(SkiesBlocks.maple_fence, maple);
    register(SkiesBlocks.maple_fence_gate, maple);
    register(SkiesBlocks.maple_bookshelf, maple);
    register(SkiesBlocks.maple_door, maple);
    register(SkiesBlocks.maple_trapdoor, maple);
    register(SkiesBlocks.maple_ladder, maple);
  }

  private static void register(Block block, MapColor color) {
    OVERRIDES.put(block, color);
  }

  /**
   * Returns the legacy Blue Skies map color override without mutating vanilla's immutable block
   * states.
   */
  public static MapColor getMapColor(BlockState state, MapColor defaultColor) {
    return OVERRIDES.getOrDefault(state.getBlock(), defaultColor);
  }
}
