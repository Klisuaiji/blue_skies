package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.biome_modifiers.PurifyBiome;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Biome modifier codecs the mod ships with.
 *
 * <p>The modifiers themselves are data files under {@code data/blue_skies/neoforge/biome_modifier};
 * this class exposes the codec registry entry and the datagen bootstrap for them.
 */
public final class SkiesBiomeModifiers {
  public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS =
      Keys.BIOME_MODIFIERS;
  public static final ResourceKey<BiomeModifier> PURIFY =
      ResourceKey.create(BIOME_MODIFIERS, BlueSkies.locate("purify"));

  private SkiesBiomeModifiers() {}

  public static void register(RegisterEvent event) {
    event.register(
        Keys.BIOME_MODIFIER_SERIALIZERS, BlueSkies.locate("purify"), () -> PurifyBiome.CODEC);
  }

  public static void bootstrap(BootstrapContext<BiomeModifier> context) {
    context.register(PURIFY, PurifyBiome.INSTANCE);
  }
}
