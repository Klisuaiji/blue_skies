package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import net.minecraft.world.level.block.state.properties.WoodType;

/**
 * Wood type definitions for the mod's wood sets, used by signs and boats.
 */
public class SkiesWoodTypes {
  // 1.21.1: custom wood types must go through WoodType.register. Its static map is what
  // SignRenderer and HangingSignRenderer iterate to build their per-type models, so a type
  // that is only constructed (never registered) yields a null model and crashes the client
  // the moment a hanging sign is rendered.
  public static final WoodType BLUEBRIGHT =
      WoodType.register(new WoodType(BlueSkies.find("bluebright"), SkiesBlockSets.BLUEBRIGHT));
  public static final WoodType STARLIT =
      WoodType.register(new WoodType(BlueSkies.find("starlit"), SkiesBlockSets.STARLIT));
  public static final WoodType FROSTBRIGHT =
      WoodType.register(new WoodType(BlueSkies.find("frostbright"), SkiesBlockSets.FROSTBRIGHT));
  public static final WoodType LUNAR =
      WoodType.register(new WoodType(BlueSkies.find("lunar"), SkiesBlockSets.LUNAR));
  public static final WoodType DUSK =
      WoodType.register(new WoodType(BlueSkies.find("dusk"), SkiesBlockSets.DUSK));
  public static final WoodType MAPLE =
      WoodType.register(new WoodType(BlueSkies.find("maple"), SkiesBlockSets.MAPLE));
  public static final WoodType COMET =
      WoodType.register(new WoodType(BlueSkies.find("comet"), SkiesBlockSets.COMET));

  public static void init() {}
}
