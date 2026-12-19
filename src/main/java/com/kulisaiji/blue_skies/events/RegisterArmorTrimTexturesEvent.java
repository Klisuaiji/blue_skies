package com.kulisaiji.blue_skies.events;

import com.kulisaiji.blue_skies.BlueSkies;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/**
 * Fired on the mod event bus while the {@code armor_trims} texture atlas is built, before sprites
 * are stitched. Add-ons use it to register extra trim pattern sprites, material palettes and
 * emissive material brightness values.
 */
public class RegisterArmorTrimTexturesEvent extends Event implements IModBusEvent {
  private static final String DARKER_SUFFIX = "_darker";
  private final Set<ResourceLocation> armorPatterns;
  private final Set<ResourceLocation> patterns;
  private final Map<String, ResourceLocation> trimMaterials;
  private final Map<ResourceKey<TrimMaterial>, Integer> materialLight;

  public RegisterArmorTrimTexturesEvent(
      Set<ResourceLocation> armorPatterns,
      Set<ResourceLocation> patterns,
      Map<String, ResourceLocation> trimMaterials,
      Map<ResourceKey<TrimMaterial>, Integer> materialLight) {
    this.armorPatterns = armorPatterns;
    this.patterns = patterns;
    this.trimMaterials = trimMaterials;
    this.materialLight = materialLight;
  }

  /**
   * Registers a trim pattern that uses the vanilla sprite layout:
   *
   * <ul>
   *   <li>{@code mod:textures/trims/models/armor/trimPattern.png}
   *   <li>{@code mod:textures/trims/models/armor/trimPattern_leggings.png}
   * </ul>
   *
   * @param trimPattern pattern key whose location is also used as the asset id
   */
  public void registerPatternSprite(ResourceKey<TrimPattern> trimPattern) {
    this.registerPatternSprite(trimPattern.location());
  }

  /**
   * Registers a trim pattern that uses the vanilla sprite layout:
   *
   * <ul>
   *   <li>{@code mod:textures/trims/models/armor/trimPattern.png}
   *   <li>{@code mod:textures/trims/models/armor/trimPattern_leggings.png}
   * </ul>
   */
  public void registerPatternSprite(ResourceLocation trimPattern) {
    if (!this.armorPatterns.add(trimPattern)) {
      BlueSkies.LOGGER.warn(
          "Registered an armor trim pattern sprite that overrides an existing pattern: {}",
          trimPattern);
    }
  }

  /** Registers an already-resolved sprite location for a trim pattern. */
  public void registerSprite(ResourceLocation trimPattern) {
    if (!this.patterns.add(trimPattern)) {
      BlueSkies.LOGGER.warn(
          "Registered an armor trim pattern sprite that overrides an existing sprite: {}",
          trimPattern);
    }
  }

  /**
   * Registers a trim material that uses the vanilla palette layout:
   * {@code mod:textures/trims/color_palettes/materialID.png}.
   *
   * @param materialID material key whose location is also used as the asset id
   * @param withDarker also register a {@code _darker} palette for matching armor materials
   */
  public void registerMaterialSprite(
      ResourceKey<TrimMaterial> materialID, boolean withDarker) {
    this.registerMaterialSprite(materialID.location().getPath(), materialID.location(), withDarker);
  }

  /**
   * Registers a trim material palette.
   *
   * @param assetName name referenced by the trim material's {@code asset_name} field
   * @param materialID source palette texture location
   * @param withDarker also register a {@code _darker} palette
   */
  public void registerMaterialSprite(
      String assetName, ResourceLocation materialID, boolean withDarker) {
    if (this.trimMaterials.put(assetName, materialID) != null) {
      BlueSkies.LOGGER.warn(
          "Registered an armor trim material palette that overrides an existing palette. "
              + "asset_name={}, material_id={}",
          assetName,
          materialID);
    }

    ResourceLocation darkerLocation = materialID.withSuffix(DARKER_SUFFIX);
    if (withDarker
        && this.trimMaterials.put(assetName + DARKER_SUFFIX, darkerLocation) != null) {
      BlueSkies.LOGGER.warn(
          "Registered an armor trim material palette that overrides an existing palette. "
              + "asset_name={}, material_id={}",
          assetName + DARKER_SUFFIX,
          darkerLocation);
    }
  }

  /** Marks a trim material as emissive at the given block light level. */
  public void registerMaterialBrightness(
      ResourceKey<TrimMaterial> material, int brightness) {
    this.materialLight.put(material, brightness);
  }
}
