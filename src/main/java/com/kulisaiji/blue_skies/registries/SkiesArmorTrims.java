package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.util.StringUtil;
import com.kulisaiji.blue_skies.events.RegisterArmorTrimTexturesEvent;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.level.ItemLike;

/**
 * Armor trim materials and patterns added by the mod.
 */
public class SkiesArmorTrims {

  public static void registerSpriteData(RegisterArmorTrimTexturesEvent event) {
    SkiesArmorTrims.Pattterns.patterns().forEach(pattern -> event.registerPatternSprite(pattern));
    SkiesArmorTrims.Materials.materials()
        .forEach(
            material ->
                event.registerMaterialSprite(
                    SkiesArmorTrims.Materials.assetID((ResourceKey<TrimMaterial>) material),
                    material.location(),
                    true));
    event.registerMaterialBrightness(SkiesArmorTrims.Materials.MOONSTONE, 15);
    event.registerMaterialBrightness(SkiesArmorTrims.Materials.SUNSTONE, 15);
  }

  public static ResourceKey<TrimMaterial> materialKey(String name) {
    return ResourceKey.create(Registries.TRIM_MATERIAL, BlueSkies.locate(name));
  }

  public static ResourceKey<TrimPattern> patternKey(String name) {
    return ResourceKey.create(Registries.TRIM_PATTERN, BlueSkies.locate(name));
  }

  public interface Materials {
    ResourceKey<TrimMaterial> MOONSTONE = materialKey("moonstone");
    ResourceKey<TrimMaterial> SUNSTONE = materialKey("sunstone");
    ResourceKey<TrimMaterial> HORIZONITE = materialKey("horizonite");
    ResourceKey<TrimMaterial> FALSITE = materialKey("falsite");
    ResourceKey<TrimMaterial> VENTIUM = materialKey("ventium");
    ResourceKey<TrimMaterial> PYROPE = materialKey("pyrope");
    ResourceKey<TrimMaterial> AQUITE = materialKey("aquite");
    ResourceKey<TrimMaterial> DIOPSIDE = materialKey("diopside");
    ResourceKey<TrimMaterial> CHAROITE = materialKey("charoite");

    static void materialBootstrap(BootstrapContext<TrimMaterial> context) {
      register(context, MOONSTONE, SkiesBlocks.moonstone_crystal, "#D9EEF7", 0.108412F);
      register(context, SUNSTONE, SkiesBlocks.sunstone_crystal, "#F6CBB7", 0.508412F);
      register(context, HORIZONITE, SkiesItems.horizonite_ingot, "#FFA43A", 0.518412F);
      register(context, FALSITE, SkiesItems.falsite_ingot, "#8980ED", 0.908412F);
      register(context, VENTIUM, SkiesItems.ventium_ingot, "#E8685C", 0.408412F);
      register(context, PYROPE, SkiesItems.pyrope_gem, "#FF8CB2", 0.418412F);
      register(context, AQUITE, SkiesItems.aquite, "#A3EDF7", 0.808412F);
      register(context, DIOPSIDE, SkiesItems.diopside_gem, "#94F252", 0.708412F);
      register(context, CHAROITE, SkiesItems.charoite, "#B289D9", 1.008412F);
    }

    static List<ResourceKey<TrimMaterial>> materials() {
      return List.of(
          MOONSTONE, SUNSTONE, HORIZONITE, FALSITE, VENTIUM, PYROPE, AQUITE, DIOPSIDE, CHAROITE);
    }

    private static void register(
        BootstrapContext<TrimMaterial> context,
        ResourceKey<TrimMaterial> key,
        ItemLike ingredient,
        String hexColor,
        float itemModelIndex) {
      TrimMaterial trimMaterial =
          TrimMaterial.create(
              assetID(key),
              ingredient.asItem(),
              itemModelIndex,
              Component.translatable(Util.makeDescriptionId("trim_material", key.location()))
                  .withStyle(Style.EMPTY.withColor(StringUtil.parseHex(hexColor))),
              Map.of());
      context.register(key, trimMaterial);
    }

    static String assetID(ResourceKey<TrimMaterial> key) {
      return key.location().getNamespace() + "-" + key.location().getPath();
    }

  }

  public interface Pattterns {
    ResourceKey<TrimPattern> BANISHED = patternKey("banished");
    ResourceKey<TrimPattern> THWARTED = patternKey("thwarted");
    ResourceKey<TrimPattern> REGROWTH = patternKey("regrowth");
    ResourceKey<TrimPattern> TOXIC = patternKey("toxic");

    static void trimBootstrap(BootstrapContext<TrimPattern> context) {
      register(context, BANISHED, SkiesItems.banished_trim);
      register(context, THWARTED, SkiesItems.thwarted_trim);
      register(context, REGROWTH, SkiesItems.regrowth_trim);
      register(context, TOXIC, SkiesItems.toxic_trim);
    }

    static List<ResourceKey<TrimPattern>> patterns() {
      return List.of(BANISHED, THWARTED, REGROWTH, TOXIC);
    }

    private static void register(
        BootstrapContext<TrimPattern> context, ResourceKey<TrimPattern> key, Item templateItem) {
      TrimPattern trimpattern =
          new TrimPattern(
              key.location(),
              BuiltInRegistries.ITEM.wrapAsHolder(templateItem),
              Component.translatable(Util.makeDescriptionId("trim_pattern", key.location())),
              false);
      context.register(key, trimpattern);
    }
  }
}
