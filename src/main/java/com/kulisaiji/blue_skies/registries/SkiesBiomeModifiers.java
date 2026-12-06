package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.biome_modifiers.PurifyBiome;
import com.kulisaiji.blue_skies.lib.gel.api.registry.RegistrarHolder;
import com.kulisaiji.blue_skies.lib.gel.api.registry.registrar.Registrar.Static;
import com.kulisaiji.blue_skies.lib.gel.api.registry.registrar.RegistrarHandler;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

/**
 * Biome modifier codecs the mod ships with.
 *
 * <p>The modifiers themselves are data files under {@code data/blue_skies/biome_modifier}; this class
 * only exposes the codec registry entries they refer to.
 */
@RegistrarHolder
public class SkiesBiomeModifiers {
  public static final RegistrarHandler<MapCodec<? extends BiomeModifier>> SERIALIZER_HANDLER =
      RegistrarHandler.getOrCreate(Keys.BIOME_MODIFIER_SERIALIZERS, "blue_skies");
  public static final Static<MapCodec<PurifyBiome>> PURIFY_SERIALIZER =
      SERIALIZER_HANDLER.createStatic("purify", () -> PurifyBiome.CODEC);

  static {
    RegistrarHandler<BiomeModifier> handler =
        RegistrarHandler.getOrCreate(Keys.BIOME_MODIFIERS, "blue_skies");
    handler.createPointer("purify", () -> PurifyBiome.INSTANCE);
  }
}
