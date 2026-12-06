package com.kulisaiji.blue_skies.asm_hooks;

import com.kulisaiji.blue_skies.registries.SkiesParticles;
import com.kulisaiji.blue_skies.lib.gel.api.util.Positions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;

/**
 * Client level hooks called from {@code ClientLevelMixin}.
 *
 * <p>Some of the mod's ambient particles are meant to be hidden by the terrain: brisk petals never
 * appear under a roof, and searing smoke is only wanted above the lava plains. Filtering before the
 * particle is spawned avoids sending packets for particles nobody sees.
 */
public class ClientLevelHooks {

  private ClientLevelHooks() {}

  /**
   * @return {@code true} when the particle must not be spawned at the given position
   */
  public static boolean shouldCancelParticle(
      ParticleOptions particleData, double x, double y, double z, ClientLevel level) {
    if (particleData.equals(SkiesParticles.BRISK_PETAL)) {
      return !level.canSeeSky(Positions.blockPos(x, y, z));
    }

    return particleData.equals(SkiesParticles.SEARING_SMOKE) && y > 55.0;
  }
}
