package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.data.providers.SkiesBiomeProv;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/**
 * Biome keys and the mod's biome registration helpers.
 */
public class SkiesBiomes {
  private static final Map<ResourceKey<Biome>, Function<BootstrapContext<?>, Biome>> BIOME_FACTORIES =
      new LinkedHashMap<>();
  public static final ResourceKey<Biome> CALMING_SKIES =
      create("calming_skies", SkiesBiomeProv.Makers::calmingSkies);
  public static final ResourceKey<Biome> BRIGHTLANDS =
      create("brightlands", SkiesBiomeProv.Makers::brightlands);
  public static final ResourceKey<Biome> SLUSHLANDS =
      create("slushlands", SkiesBiomeProv.Makers::slushlands);
  public static final ResourceKey<Biome> FROSTBITTEN_FOREST =
      create("frostbitten_forest", c -> SkiesBiomeProv.Makers.frostbittenForest(c, false));
  public static final ResourceKey<Biome> FROSTBITTEN_FOREST_CLEARING =
      create("frostbitten_forest_clearing", c -> SkiesBiomeProv.Makers.frostbittenForest(c, true));
  public static final ResourceKey<Biome> PEEKING_OCEAN =
      create("peeking_ocean", c -> SkiesBiomeProv.Makers.peekingOcean(c, false, false));
  public static final ResourceKey<Biome> DEEP_PEEKING_OCEAN =
      create("deep_peeking_ocean", c -> SkiesBiomeProv.Makers.peekingOcean(c, true, false));
  public static final ResourceKey<Biome> BRUMBLE_FOREST =
      create("brumble_forest", c -> SkiesBiomeProv.Makers.peekingOcean(c, true, true));
  public static final ResourceKey<Biome> MIDDAY_SHORE =
      create("midday_shore", SkiesBiomeProv.Makers::middayShore);
  public static final ResourceKey<Biome> SNOW_COVERED_PINES =
      create("snow_covered_pines", SkiesBiomeProv.Makers::snowCoveredPines);
  public static final ResourceKey<Biome> BRISK_MEADOW =
      create("brisk_meadow", SkiesBiomeProv.Makers::briskMeadow);
  public static final ResourceKey<Biome> POLAR_HIGHLAND =
      create("polar_highland", SkiesBiomeProv.Makers::polarHighland);
  public static final ResourceKey<Biome> UNORTHODOX_VALLEY =
      create("unorthodox_valley", SkiesBiomeProv.Makers::unorthodoxValley);
  public static final ResourceKey<Biome> SHADED_WOODLANDS =
      create("shaded_woodlands", SkiesBiomeProv.Makers::shadedWoodlands);
  public static final ResourceKey<Biome> CRYSTAL_DUNES =
      create("crystal_dunes", c -> SkiesBiomeProv.Makers.crystalDunes(c, false));
  public static final ResourceKey<Biome> CRYSTAL_DUNES_SPIKES =
      create("crystal_dunes_spikes", c -> SkiesBiomeProv.Makers.crystalDunes(c, true));
  public static final ResourceKey<Biome> SUNSET_MAPLE_FOREST =
      create("sunset_maple_forest", SkiesBiomeProv.Makers::sunsetMapleForest);
  public static final ResourceKey<Biome> RISING_CREEK =
      create("rising_creek", SkiesBiomeProv.Makers::risingCreek);
  public static final ResourceKey<Biome> MOONLIT_RESERVOIR =
      create("moonlit_reservoir", SkiesBiomeProv.Makers::moonlitReservoir);
  public static final ResourceKey<Biome> CRYSTAL_ROUGHS =
      create("crystal_roughs", SkiesBiomeProv.Makers::crystalRoughs);
  public static final ResourceKey<Biome> SEARING_GRASSLAND =
      create("searing_grassland", SkiesBiomeProv.Makers::searingGrassland);
  public static final ResourceKey<Biome> CRESCENT_ORCHARD =
      create("crescent_orchard", c -> SkiesBiomeProv.Makers.crescentOrchard(c, false));
  public static final ResourceKey<Biome> CRESCENT_ORCHARD_LAKE =
      create("crescent_orchard_lake", c -> SkiesBiomeProv.Makers.crescentOrchard(c, true));
  public static final List<ResourceKey<Biome>> EVERBRIGHT_BIOMES = new ArrayList<>();
  public static final List<ResourceKey<Biome>> EVERDAWN_BIOMES = new ArrayList<>();

  static {
    register(
        Arrays.asList(
            CALMING_SKIES,
            BRIGHTLANDS,
            SLUSHLANDS,
            FROSTBITTEN_FOREST,
            PEEKING_OCEAN,
            MIDDAY_SHORE),
        true);
    register(
        Arrays.asList(
            UNORTHODOX_VALLEY, SHADED_WOODLANDS, CRYSTAL_DUNES, SUNSET_MAPLE_FOREST, RISING_CREEK),
        false);
    register(
        Arrays.asList(
            SNOW_COVERED_PINES,
            DEEP_PEEKING_OCEAN,
            BRISK_MEADOW,
            POLAR_HIGHLAND,
            FROSTBITTEN_FOREST_CLEARING,
            BRUMBLE_FOREST),
        true);
    register(
        Arrays.asList(
            MOONLIT_RESERVOIR,
            CRYSTAL_ROUGHS,
            SEARING_GRASSLAND,
            CRESCENT_ORCHARD,
            CRESCENT_ORCHARD_LAKE,
            CRYSTAL_DUNES_SPIKES),
        false);
  }

  public static void register(List<ResourceKey<Biome>> biome, boolean inEverbright) {
    (inEverbright ? EVERBRIGHT_BIOMES : EVERDAWN_BIOMES).addAll(biome);
  }

  public static void bootstrap(BootstrapContext<Biome> context) {
    BIOME_FACTORIES.forEach((key, factory) -> context.register(key, factory.apply(context)));
  }

  private static ResourceKey<Biome> create(String name, Function<BootstrapContext<?>, Biome> biome) {
    ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, BlueSkies.locate(name));
    BIOME_FACTORIES.put(key, biome);
    return key;
  }
}
