package com.kulisaiji.blue_skies.util;

import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import net.minecraft.world.entity.Mob;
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

  /**
   * Drops a target that was picked up while the sky was dark. The targeting goal's predicate is only
   * consulted when a target is acquired, so without this a creature that started hunting at dusk
   * would keep chasing the player long after sunrise.
   */
  public static void clearTargetInDaylight(Mob mob) {
    if (mob.level().isClientSide) {
      return;
    }
    if (mob.getTarget() != null && isSkyDay(mob.level())) {
      mob.setTarget(null);
    }
  }
}
