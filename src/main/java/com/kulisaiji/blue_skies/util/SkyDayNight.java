package com.kulisaiji.blue_skies.util;

import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

/**
 * Weather helpers for the Blue Skies dimensions.
 *
 * <p>The Blue Skies dimensions keep a fixed sky (eternal daylight in Everbright, eternal dusk in
 * Everdawn) - there is no day/night cycle. Dynamic conditions come from weather instead: storms
 * make hostile creatures aggressive and clear skies keep them calm. The method names keep the
 * historic {@code Day}/{@code Night} wording so existing call sites do not need to change, but the
 * implementation is now driven by {@link Level#isRaining()}.
 */
public final class SkyDayNight {
  private SkyDayNight() {}

  /** @return whether the level is a Blue Skies dimension and a storm is currently raging */
  public static boolean isSkyNight(Level level) {
    return level != null
        && SkiesDimensions.inSkyDimension(level.dimension())
        && (level.isRaining() || level.isThundering());
  }

  /** @return whether the level is a Blue Skies dimension and the weather is clear */
  public static boolean isSkyDay(Level level) {
    return level != null
        && SkiesDimensions.inSkyDimension(level.dimension())
        && !level.isRaining()
        && !level.isThundering();
  }

  /**
   * Drops a target that was picked up while a storm was raging. The targeting goal's predicate is
   * only consulted when a target is acquired, so without this a creature that started hunting in a
   * storm would keep chasing the player long after the sky cleared.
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
