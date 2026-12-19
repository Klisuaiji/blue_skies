package com.kulisaiji.blue_skies.data.objects.tags;

import com.kulisaiji.blue_skies.BlueSkies;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public class SkiesStructureTags {
  public static final TagKey<Structure> DUNGEONS = tag("dungeons");
  public static final TagKey<Structure> GATEKEEPER_HOUSES = tag("gatekeeper_houses");
  public static final TagKey<Structure> TREE_DISALLOWED = tag("tree_disallowed");
  public static final TagKey<Structure> LAKE_PROOF = tag("lake_proof");

  public static void init() {}

  private static TagKey<Structure> tag(String key) {
    return TagKey.create(Registries.STRUCTURE, BlueSkies.locate(key));
  }
}
