package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.entities.util.damage_source.SummonedDamageSource;
import javax.annotation.Nonnull;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SkiesDamageSources {
  private final DamageSource summon;
  private final Registry<DamageType> damageTypes;

  public SkiesDamageSources(RegistryAccess registryAccess) {
    this.damageTypes = registryAccess.registryOrThrow(Registries.DAMAGE_TYPE);
    this.summon = this.source(SkiesDamageTypes.SUMMON.getKey());
  }

  /**
   * Builds the damage sources for the level on every call.
   *
   * <p>Caching them used to keep references to {@code DamageType} instances of the world they were
   * created in, which the network encoder cannot resolve after a world reload ("Failed to encode
   * packet damage_event").
   */
  public static SkiesDamageSources get(Level level) {
    return new SkiesDamageSources(level.registryAccess());
  }

  public static SkiesDamageSources get(Entity entityToHurt) {
    return get(entityToHurt.level());
  }

  private DamageSource source(ResourceKey<DamageType> type) {
    return new DamageSource(this.damageTypes.getHolderOrThrow(type));
  }

  private DamageSource source(ResourceKey<DamageType> type, Entity directEntity) {
    return new DamageSource(this.damageTypes.getHolderOrThrow(type), directEntity);
  }

  private DamageSource source(ResourceKey<DamageType> type, Entity directEntity, Entity causer) {
    return new DamageSource(this.damageTypes.getHolderOrThrow(type), directEntity, causer);
  }

  public DamageSource crusherRoot(Entity root, Entity caster) {
    return this.source(SkiesDamageTypes.CRUSHER_ROOT.getKey(), root, caster);
  }

  public DamageSource fallingSpike(Entity spike, Entity dropper) {
    return this.source(
        dropper != null
            ? SkiesDamageTypes.FALLING_SPIKE_INDIRECT.getKey()
            : SkiesDamageTypes.FALLING_SPIKE.getKey(),
        spike,
        dropper);
  }

  public DamageSource summon(@Nonnull Entity directEntity, @Nonnull LivingEntity summoner) {
    return new SummonedDamageSource(this.summon.typeHolder(), directEntity, summoner);
  }

  public DamageSource ember(Entity directEntity) {
    return this.source(SkiesDamageTypes.EMBER.getKey(), directEntity);
  }

  public DamageSource bite(Entity directEntity) {
    return this.source(SkiesDamageTypes.BITE.getKey(), directEntity);
  }

  public DamageSource strangeLightning(Entity bolt, Entity caster) {
    return this.source(SkiesDamageTypes.STRANGE_LIGHTNING.getKey(), bolt, caster);
  }

  public DamageSource fluctuantSphere(Entity sphere, Entity caster) {
    return this.source(SkiesDamageTypes.FLUCTUANT_SPHERE.getKey(), sphere, caster);
  }

  public DamageSource venomSpit() {
    return this.venomSpit(null, null);
  }

  public DamageSource venomSpit(Entity spit, Entity shooter) {
    return this.source(
        shooter != null
            ? SkiesDamageTypes.VENOM_SPIT_INDIRECT.getKey()
            : SkiesDamageTypes.VENOM_SPIT.getKey(),
        spit,
        shooter);
  }

  public DamageSource slam(Entity directEntity) {
    return this.source(SkiesDamageTypes.SLAM.getKey(), null, directEntity);
  }
}
