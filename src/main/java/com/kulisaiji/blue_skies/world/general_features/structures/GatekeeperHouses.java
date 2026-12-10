package com.kulisaiji.blue_skies.world.general_features.structures;

import com.kulisaiji.blue_skies.BlueSkies;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * The gatekeeper huts come in two flavours: one is built around the portal to the everdawn
 * (恒晓之地), the other around the portal to the everbright (永夜之地).
 *
 * <p>The flavour is derived from the template that the hut was built from, so it is stable across
 * reloads and can be resolved again later when a gatekeeper sells a map to the opposite flavour.
 */
public final class GatekeeperHouses {
  private static final ResourceKey<Structure> PLAINS =
      ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate("gatekeeper_house_plains"));
  private static final ResourceKey<Structure> MOUNTAIN =
      ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate("gatekeeper_house_mountain"));
  private static final ResourceKey<Structure> SNOWY =
      ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate("gatekeeper_house_snowy"));

  /** Huts that hold the everdawn portal. */
  public static final List<ResourceKey<Structure>> EVERDAWN_HOUSES = List.of(PLAINS, MOUNTAIN);

  /** Huts that hold the everbright portal. */
  public static final List<ResourceKey<Structure>> EVERBRIGHT_HOUSES = List.of(SNOWY);

  private GatekeeperHouses() {}

  /** @return whether the hut template belongs to the everdawn flavour */
  public static boolean isEverdawn(ResourceLocation template) {
    String path = template.getPath();
    return path.contains("/plains/") || path.contains("/mountain/");
  }

  /** @return the structures a gatekeeper of the given flavour should point adventurers at */
  public static List<ResourceKey<Structure>> oppositeOf(boolean everdawn) {
    return everdawn ? EVERBRIGHT_HOUSES : EVERDAWN_HOUSES;
  }
}
