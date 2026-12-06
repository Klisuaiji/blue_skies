package com.kulisaiji.blue_skies.lib.gel.core.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;

/**
 * Holds the per-trim-material emission levels registered through
 * {@code RegisterArmorTrimTexturesEvent}. The embedded structure_gel client
 * hooks fill this map while the armor trim atlas is stitched, and the armor
 * layer mixin reads it back to brighten emissive trim palettes (for example
 * Blue Skies' moonstone material).
 */
public final class TrimLightData
{
	public static final Map<ResourceKey<? extends Registry<?>>, java.util.List<ResourceKey<?>>> REGISTRY_KEYS = new HashMap<>();
	public static Map<ResourceKey<TrimMaterial>, Integer> MATERIAL_LIGHT = new HashMap<>();

	private TrimLightData()
	{
	}

	/**
	 * @return the block light level requested for the trim's material, or -1
	 *         when the material did not opt into custom brightness.
	 */
	public static int getMaterialBrightness(ArmorTrim trim)
	{
		var key = trim.material().unwrapKey();
		return key.map(k -> MATERIAL_LIGHT.getOrDefault(k, -1)).orElse(-1);
	}
}
