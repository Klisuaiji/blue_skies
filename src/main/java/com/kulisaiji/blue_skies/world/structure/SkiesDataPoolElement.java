package com.kulisaiji.blue_skies.world.structure;

import com.kulisaiji.blue_skies.registries.SkiesStructurePoolElements;
import com.kulisaiji.blue_skies.world.util.structure_processors.AirIgnoreProcessor;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * A vanilla {@link SinglePoolElement} that also runs the Blue Skies data marker handlers.
 *
 * <p>Vanilla's {@code single_pool_element} silently drops {@code structure_block} blocks in
 * {@code DATA} mode (the {@code BlockIgnoreProcessor.STRUCTURE_BLOCK} runs before any custom
 * processor), so a jigsaw piece built from one of our templates would lose its gatekeeper, chests,
 * spawners and villagers. This element keeps vanilla placement and data marker extraction, and
 * dispatches the markers to {@link SkiesDataMarkerHandlers}. Air blocks in the template are kept
 * transparent like before (see {@link AirIgnoreProcessor}).
 */
public final class SkiesDataPoolElement extends SinglePoolElement {
  public static final MapCodec<SkiesDataPoolElement> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      templateCodec(),
                      processorsCodec(),
                      projectionCodec(),
                      overrideLiquidSettingsCodec())
                  .apply(instance, SkiesDataPoolElement::new));

  public SkiesDataPoolElement(
      Either<ResourceLocation, StructureTemplate> template,
      Holder<StructureProcessorList> processors,
      StructureTemplatePool.Projection projection,
      Optional<LiquidSettings> overrideLiquidSettings) {
    super(template, processors, projection, overrideLiquidSettings);
  }

  @Override
  protected StructurePlaceSettings getSettings(
      Rotation rotation, BoundingBox boundingBox, LiquidSettings liquidSettings, boolean offset) {
    StructurePlaceSettings settings =
        super.getSettings(rotation, boundingBox, liquidSettings, offset);
    // Template air is removed before placement so it never overwrites existing terrain.
    settings.getProcessors().add(0, AirIgnoreProcessor.INSTANCE);
    return settings;
  }

  @Override
  public boolean place(
      StructureTemplateManager templateManager,
      WorldGenLevel level,
      StructureManager structureManager,
      ChunkGenerator generator,
      BlockPos offset,
      BlockPos pos,
      Rotation rotation,
      BoundingBox boundingBox,
      RandomSource random,
      LiquidSettings liquidSettings,
      boolean keepJigsaws) {
    StructureTemplate template = this.template.map(templateManager::getOrCreate, Function.identity());
    StructurePlaceSettings settings =
        this.getSettings(rotation, boundingBox, liquidSettings, keepJigsaws);
    if (!template.placeInWorld(level, offset, pos, settings, random, 18)) {
      return false;
    }

    ResourceLocation templateId = this.template.left().orElse(null);
    for (StructureTemplate.StructureBlockInfo marker :
        this.getDataMarkers(templateManager, offset, rotation, false)) {
      // getDataMarkers returns template-local positions; translate them to world coordinates and
      // only handle the markers that fall inside the chunk currently being decorated (same bounds
      // that placeInWorld used for the blocks), so a multi-chunk piece runs each marker once.
      BlockPos markerPos =
          StructureTemplate.calculateRelativePosition(settings, marker.pos()).offset(offset);
      if (!boundingBox.isInside(markerPos)) {
        continue;
      }
      CompoundTag nbt = marker.nbt();
      if (nbt != null) {
        SkiesDataMarkerHandlers.handle(
            templateId, nbt.getString("metadata"), markerPos, level, random, rotation);
      }
    }
    return true;
  }

  @Override
  public StructurePoolElementType<?> getType() {
    return SkiesStructurePoolElements.DATA_POOL_ELEMENT;
  }
}