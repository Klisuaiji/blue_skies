package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Point of interest types used by the villager professions.
 */
public final class SkiesPoiTypes {
  public static final ResourceKey<PoiType> STAR_EMITTER = key("star_emitter");
  public static final ResourceKey<PoiType> TROUGH = key("trough");
  public static final ResourceKey<PoiType> TOOL_BOX = key("tool_box");
  public static final ResourceKey<PoiType> BAG_OF_SPOILS = key("bag_of_spoils");
  public static final ResourceKey<PoiType> SUMMONING_TABLE = key("summoning_table");
  public static final ResourceKey<PoiType> ALCHEMY_TABLE = key("alchemy_table");
  public static final ResourceKey<PoiType> EVERBRIGHT_PORTAL = key("everbright_portal");
  public static final ResourceKey<PoiType> EVERDAWN_PORTAL = key("everdawn_portal");
  public static final ResourceKey<PoiType> SPIDER_NEST = key("spider_nest");
  public static final ResourceKey<PoiType> KEYSTONE = key("keystone");
  public static final ResourceKey<PoiType> WARDING_PEARL = key("warding_pearl");

  private SkiesPoiTypes() {}

  private static ResourceKey<PoiType> key(String name) {
    return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, BlueSkies.locate(name));
  }

  public static void register(RegisterEvent event) {
    register(event, STAR_EMITTER, 1, SkiesBlocks.star_emitter);
    register(event, TROUGH, 1, SkiesBlocks.trough);
    register(event, TOOL_BOX, 1, SkiesBlocks.tool_box);
    register(event, BAG_OF_SPOILS, 1, SkiesBlocks.bag_of_spoils);
    register(event, SUMMONING_TABLE, 1, SkiesBlocks.summoning_table);
    register(event, ALCHEMY_TABLE, 1, SkiesBlocks.alchemy_table);
    register(event, EVERBRIGHT_PORTAL, 0, SkiesBlocks.everbright_portal);
    register(event, EVERDAWN_PORTAL, 0, SkiesBlocks.everdawn_portal);
    register(event, SPIDER_NEST, 0, SkiesBlocks.spider_nest);
    register(
        event,
        KEYSTONE,
        0,
        SkiesBlocks.bright_blinding_keystone,
        SkiesBlocks.dawn_blinding_keystone,
        SkiesBlocks.nature_keystone,
        SkiesBlocks.poison_keystone);
    register(event, WARDING_PEARL, 0, SkiesBlocks.warding_pearl, SkiesBlocks.wall_warding_pearl);
  }

  private static void register(RegisterEvent event, ResourceKey<PoiType> key, int ticket, Block... blocks) {
    event.register(Registries.POINT_OF_INTEREST_TYPE, key.location(), () -> new PoiType(getAllStates(blocks), ticket, 1));
  }

  private static Set<BlockState> getAllStates(Block block) {
    return Set.copyOf(block.getStateDefinition().getPossibleStates());
  }

  public static Set<BlockState> getAllStates(Block... blocks) {
    return Arrays.stream(blocks).flatMap(b -> getAllStates(b).stream()).collect(Collectors.toSet());
  }
}
