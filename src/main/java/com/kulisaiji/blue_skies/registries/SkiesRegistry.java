package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.world.SkiesChunkGenerator;
import com.kulisaiji.blue_skies.world.everbright.EverbrightChunkGenerator;
import com.kulisaiji.blue_skies.world.everbright.biome.provider.EverbrightBiomeSource;
import com.kulisaiji.blue_skies.world.everdawn.EverdawnChunkGenerator;
import com.kulisaiji.blue_skies.world.everdawn.biome.provider.EverdawnBiomeSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Single entry point for all of the mod's registry writes.
 *
 * <p>{@code RegisterEvent} fires once per registry; this class dispatches on the registry key so
 * every {@code Skies*} class is only touched during the window in which its registry accepts
 * entries. Keeping the dispatch in one place means the order of registration is explicit and a new
 * registry only needs one branch and one {@code init} call.
 *
 * <p>Capabilities are registered separately in {@link #registerCapabilities}; NeoForge requires
 * them to be attached to the block entity type rather than to the registry object.
 */
public class SkiesRegistry {
  /**
   * Registers every object the mod owns.
   *
   * <p>The branches are intentionally ordered by dependency (blocks before block items, entity
   * types before attributes) so a class can rely on the objects registered by an earlier branch.
   */
  @SubscribeEvent
  public static void onRegistry(RegisterEvent event) {
    if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
      SkiesEntityTypes.init(event);
      SkiesVillagers.initVillagerTypes();
    } else if (event.getRegistryKey().equals(Registries.ITEM)) {
      SkiesItems.init(event);
    } else if (event.getRegistryKey().equals(Registries.BLOCK)) {
      SkiesBlocks.init(event);
    } else if (event.getRegistryKey().equals(Registries.MENU)) {
      SkiesContainers.init(event);
    } else if (event.getRegistryKey().equals(Registries.MOB_EFFECT)) {
      SkiesEffects.init(event);
    } else if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
      SkiesSounds.init();
    } else if (event.getRegistryKey().equals(Registries.RECIPE_SERIALIZER)) {
      SkiesRecipes.init(event);
    } else if (event.getRegistryKey().equals(Registries.LOOT_FUNCTION_TYPE)) {
      SkiesLootFunctions.init(event);
    } else if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
      SkiesBlockEntityTypes.init(event);
    } else if (event.getRegistryKey().equals(Registries.SCHEDULE)) {
      SkiesSchedules.init(event);
    } else if (event.getRegistryKey().equals(Registries.VILLAGER_PROFESSION)) {
      SkiesVillagers.init(event);
    } else if (event.getRegistryKey().equals(Registries.FEATURE)) {
      SkiesFeatures.init(event);
    } else if (event.getRegistryKey().equals(Registries.CARVER)) {
      SkiesFeatures.Carvers.init(event);
    } else if (event.getRegistryKey().equals(Registries.PARTICLE_TYPE)) {
      SkiesParticles.init(event);
    } else if (event.getRegistryKey().equals(Registries.STRUCTURE_PROCESSOR)) {
      SkiesStructureProcessors.init();
    } else if (event.getRegistryKey().equals(Registries.STRUCTURE_TYPE)) {
      SkiesStructures.initTypes(event);
    } else if (event.getRegistryKey().equals(Registries.STRUCTURE_PIECE)) {
      SkiesStructures.initPieces(event);
    } else if (event.getRegistryKey().equals(Registries.STRUCTURE_POOL_ELEMENT)) {
      SkiesStructurePoolElements.init();
    } else if (event.getRegistryKey().equals(Registries.CHUNK_GENERATOR)) {
      event.register(
          Registries.CHUNK_GENERATOR,
          BlueSkies.locate("skies_chunk_generator"),
          () -> SkiesChunkGenerator.SKIES_CODEC);
      event.register(
          Registries.CHUNK_GENERATOR,
          BlueSkies.locate("everbright"),
          () -> EverbrightChunkGenerator.EVERBRIGHT_CODEC);
      event.register(
          Registries.CHUNK_GENERATOR,
          BlueSkies.locate("everdawn"),
          () -> EverdawnChunkGenerator.EVERDAWN_CODEC);
    } else if (event.getRegistryKey().equals(Registries.MATERIAL_CONDITION)) {
      // No custom surface condition sources in 1.21.1 (SurfaceRules.Condition is package-private).
    } else if (event.getRegistryKey().equals(Registries.MATERIAL_RULE)) {
      event.register(
          Registries.MATERIAL_RULE,
          BlueSkies.locate("crystal_roughness"),
          () -> SkiesSurfaceRules.CrystalRoughness.CODEC.codec());
      event.register(
          Registries.MATERIAL_RULE,
          BlueSkies.locate("reservoir_muddiness"),
          () -> SkiesSurfaceRules.ReservoirMuddiness.CODEC.codec());
    } else if (event.getRegistryKey().equals(Registries.BIOME_SOURCE)) {
      event.register(
          Registries.BIOME_SOURCE,
          BlueSkies.locate("everbright"),
          () -> EverbrightBiomeSource.CODEC);
      event.register(
          Registries.BIOME_SOURCE, BlueSkies.locate("everdawn"), () -> EverdawnBiomeSource.CODEC);
    } else if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
      SkiesCreativeTabs.init(event);
    } else if (event.getRegistryKey().equals(Registries.TRIGGER_TYPE)) {
      SkiesTriggers.init();
    } else if (event.getRegistryKey().equals(Registries.CUSTOM_STAT)) {
      SkiesStats.init();
    } else if (event.getRegistryKey().equals(Registries.POINT_OF_INTEREST_TYPE)) {
      SkiesPoiTypes.register(event);
    } else if (event.getRegistryKey().equals(Registries.BLOCK_TYPE)) {
      SkiesBlockTypes.register(event);
    } else if (event.getRegistryKey().equals(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS)) {
      SkiesBiomeModifiers.register(event);
    }
  }

  @SubscribeEvent
  public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    registerItemHandler(event, SkiesBlockEntityTypes.SNOWCAP_OVEN);
    registerItemHandler(event, SkiesBlockEntityTypes.HORIZONITE_FORGE);
  }

  /**
   * Registers the sided inventory capability for a container block entity (1.21.1 capability API).
   */
  private static <T extends BlockEntity & WorldlyContainer> void registerItemHandler(
      RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
    event.registerBlockEntity(
        ItemHandler.BLOCK,
        type,
        (blockEntity, side) ->
            side == null ? new InvWrapper(blockEntity) : new SidedInvWrapper(blockEntity, side));
  }
}
