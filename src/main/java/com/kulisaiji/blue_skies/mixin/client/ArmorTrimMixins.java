package com.kulisaiji.blue_skies.mixin.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.client.util.TrimLightData;
import com.kulisaiji.blue_skies.events.RegisterArmorTrimTexturesEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceList;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.neoforged.fml.ModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Client mixins that add modded trim sprites and emissive trim materials. */
public final class ArmorTrimMixins {
  private static final ResourceLocation ARMOR_TRIMS_ATLAS =
      ResourceLocation.withDefaultNamespace("armor_trims");
  private static final ResourceLocation BLOCKS_ATLAS =
      ResourceLocation.withDefaultNamespace("blocks");
  private static final ResourceLocation VANILLA_TRIM_PALETTE =
      ResourceLocation.withDefaultNamespace("trims/color_palettes/trim_palette");

  private ArmorTrimMixins() {}

  /** Result of firing {@link RegisterArmorTrimTexturesEvent} for one atlas load. */
  private record TrimRegistrations(
      Set<ResourceLocation> armorPatterns,
      Set<ResourceLocation> patterns,
      Map<String, ResourceLocation> trimMaterials,
      Map<ResourceKey<TrimMaterial>, Integer> materialLight) {
    static TrimRegistrations collect() {
      TrimRegistrations registrations =
          new TrimRegistrations(
              new HashSet<>(), new HashSet<>(), new HashMap<>(), new HashMap<>());
      ModLoader.postEvent(new RegisterArmorTrimTexturesEvent(
          registrations.armorPatterns,
          registrations.patterns,
          registrations.trimMaterials,
          registrations.materialLight));
      TrimLightData.setMaterialLight(registrations.materialLight);
      return registrations;
    }
  }

  @Mixin(value = SpriteSourceList.class, remap = false)
  private abstract static class SpriteSourceListMixin {
    /** Appends modded pattern and palette sprites to a vanilla trim atlas source. */
    @Inject(at = @At("RETURN"), method = "load")
    private static void onLoadReturn(
        ResourceManager resourceManager,
        ResourceLocation atlasLocation,
        CallbackInfoReturnable<SpriteSourceList> callback) {
      try {
        boolean armorAtlas = atlasLocation.equals(ARMOR_TRIMS_ATLAS);
        boolean blocksAtlas = atlasLocation.equals(BLOCKS_ATLAS);
        if (!armorAtlas && !blocksAtlas) {
          return;
        }

        TrimRegistrations registrations = TrimRegistrations.collect();
        SpriteSourceList spriteSources = callback.getReturnValue();
        for (SpriteSource source : ((SpriteSourceListMixin) (Object) spriteSources).getSources()) {
          if (!(source instanceof PalettedPermutations permutations)
              || !permutations.paletteKey.equals(VANILLA_TRIM_PALETTE)) {
            continue;
          }

          if (armorAtlas) {
            List<ResourceLocation> patternLocations =
                Stream.concat(
                        registrations.armorPatterns.stream(),
                        registrations.armorPatterns.stream().map(rl -> rl.withSuffix("_leggings")))
                    .map(rl -> rl.withPrefix("trims/models/armor/"))
                    .toList();
            permutations.textures =
                ImmutableList.<ResourceLocation>builder()
                    .addAll(permutations.textures)
                    .addAll(patternLocations)
                    .addAll(registrations.patterns)
                    .build();
          }

          Map<String, ResourceLocation> paletteLocations =
              registrations.trimMaterials.entrySet().stream()
                  .collect(
                      java.util.stream.Collectors.toMap(
                          Map.Entry::getKey,
                          entry -> entry.getValue().withPrefix("trims/color_palettes/")));
          permutations.permutations =
              ImmutableMap.<String, ResourceLocation>builder()
                  .putAll(permutations.permutations)
                  .putAll(paletteLocations)
                  .build();
        }
      } catch (IllegalAccessError e) {
        // Usually caused by a mod missing a dependency or access transformer.
        BlueSkies.LOGGER.error(
            "Could not register armour trim textures: a mod dependency is probably missing", e);
      } catch (Exception e) {
        BlueSkies.LOGGER.error("Could not register armour trim textures", e);
      }
    }

    @Accessor("sources")
    abstract List<SpriteSource> getSources();
  }

  @Mixin(value = HumanoidArmorLayer.class, remap = false)
  private abstract static class EquipmentLayerRendererMixin {
    /** Raises the block light passed to trim rendering for emissive trim materials. */
    @ModifyVariable(
        method =
            "renderTrim(Lnet/minecraft/core/Holder;Lcom/mojang/blaze3d/vertex/PoseStack;"
                + "Lnet/minecraft/client/renderer/MultiBufferSource;I"
                + "Lnet/minecraft/world/item/armortrim/ArmorTrim;"
                + "Lnet/minecraft/client/model/HumanoidModel;Z)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0)
    private int modifyTrimLight(
        int packedLight,
        Holder<ArmorMaterial> material,
        PoseStack poseStack,
        MultiBufferSource buffers,
        int targetPackedLight,
        ArmorTrim trim,
        HumanoidModel<?> model,
        boolean inner) {
      int customBlockLight = TrimLightData.getMaterialBrightness(trim);
      if (customBlockLight > -1) {
        return LightTexture.pack(
            Math.max(customBlockLight, LightTexture.block(packedLight)),
            LightTexture.sky(packedLight));
      }
      return packedLight;
    }
  }
}
