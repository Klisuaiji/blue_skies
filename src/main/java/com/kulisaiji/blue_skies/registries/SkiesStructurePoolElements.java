package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.world.structure.SkiesDataPoolElement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;

/**
 * Pool element types registered by the mod.
 *
 * <p>The only custom element is {@code blue_skies:data_pool_element}: a regular vanilla single pool
 * element that additionally runs the data marker handlers (gatekeeper, bunker, village) after the
 * template has been placed. Everything else uses the vanilla pool element types directly.
 */
public final class SkiesStructurePoolElements {
  public static final StructurePoolElementType<SkiesDataPoolElement> DATA_POOL_ELEMENT =
      () -> SkiesDataPoolElement.CODEC;

  private SkiesStructurePoolElements() {}

  public static void init() {
    Registry.register(
        BuiltInRegistries.STRUCTURE_POOL_ELEMENT,
        BlueSkies.locate("data_pool_element"),
        DATA_POOL_ELEMENT);
  }
}
