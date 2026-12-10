package com.kulisaiji.blue_skies.util;

import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import net.minecraft.world.level.Level;

/**
 * Day/night helpers for the Blue Skies dimensions.
 *
 * <p>Both dimensions run a real day/night cycle now, and a few creatures only become aggressive
 * once the sky is dark.
 */
public final class SkyDayNight {
  private SkyDayNight() {}

  /** @return whether the level is a Blue Skies dimension and its sky is currently dark */
  public static boolean isSkyNight(Level level) {
    return level != null && SkiesDimensions.inSkyDimension(level.dimension()) && !level.isDay();
  }

  /** @return whether the level is a Blue Skies dimension and the sun is up */
  public static boolean isSkyDay(Level level) {
    return level != null && SkiesDimensions.inSkyDimension(level.dimension()) && level.isDay();
  }
}
