package com.kulisaiji.blue_skies.client.util;

import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;

/**
 * Holds the per-trim-material emission levels registered through
 * {@link com.kulisaiji.blue_skies.events.RegisterArmorTrimTexturesEvent}. The atlas hook fills this
 * map while the armor trim atlas is stitched, and the armor layer mixin reads it back to brighten
 * emissive trim palettes (for example Blue Skies' moonstone material).
 */
public final class TrimLightData {
  private static volatile Map<ResourceKey<TrimMaterial>, Integer> materialLight = Map.of();

  private TrimLightData() {}

  /** Replaces the current brightness map; used while the trim atlas is stitched. */
  public static void setMaterialLight(Map<ResourceKey<TrimMaterial>, Integer> light) {
    materialLight = Map.copyOf(light);
  }

  /**
   * @return the block light level requested for the trim's material, or -1 when the material did
   *     not opt into custom brightness.
   */
  public static int getMaterialBrightness(ArmorTrim trim) {
    return trim
        .material()
        .unwrapKey()
        .map(key -> materialLight.getOrDefault(key, -1))
        .orElse(-1);
  }
}
