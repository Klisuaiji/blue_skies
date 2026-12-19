package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/**
 * Damage type keys the mod uses.
 *
 * <p>The types are declared in {@code data/blue_skies/damage_type}; code should hold the key and create
 * a {@code DamageSource} per call rather than caching one.
 */
public class SkiesDamageTypes {
  public static final ResourceKey<DamageType> CRUSHER_ROOT = create("root");
  public static final ResourceKey<DamageType> FALLING_SPIKE = create("rock_stab");
  public static final ResourceKey<DamageType> FALLING_SPIKE_INDIRECT = create("rock_stab.mob");
  public static final ResourceKey<DamageType> SUMMON = create("summon");
  public static final ResourceKey<DamageType> EMBER = create("ember");
  public static final ResourceKey<DamageType> BITE = create("bite");
  public static final ResourceKey<DamageType> STRANGE_LIGHTNING = create("summoned_lightning");
  public static final ResourceKey<DamageType> FLUCTUANT_SPHERE = create("fluctuant_sphere");
  public static final ResourceKey<DamageType> VENOM_SPIT = create("venom_spit");
  public static final ResourceKey<DamageType> VENOM_SPIT_INDIRECT = create("venom_spit.mob");
  public static final ResourceKey<DamageType> SLAM = create("slam");

  private static ResourceKey<DamageType> create(String name) {
    return ResourceKey.create(Registries.DAMAGE_TYPE, BlueSkies.locate(name));
  }
}
