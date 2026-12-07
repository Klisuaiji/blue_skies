package com.kulisaiji.blue_skies.world.everbright.gen.structures.nature_dungeon;

import com.kulisaiji.blue_skies.registries.SkiesStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class NatureDungeonStructure extends Structure {
  public static final MapCodec<NatureDungeonStructure> CODEC =
      Structure.simpleCodec(NatureDungeonStructure::new);

  public NatureDungeonStructure(StructureSettings settings) {
    super(settings);
  }

  /**
   * Vertical space the dungeon occupies above its anchor block. The dungeon stacks five floors of
   * roughly fifteen blocks each on top of the anchor, so anchoring it deeper than this makes the
   * top floors poke out of the terrain (giant stone plateaus and open rooms in the sky).
   */
  private static final int DUNGEON_HEIGHT = 80;

  public void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
    ChunkPos chunkPos = context.chunkPos();
    WorldgenRandom random = context.random();
    int surfaceY = getSurfaceY(context);
    NatureDungeonPieces.assemble(
        context.structureTemplateManager(),
        new BlockPos(chunkPos.x * 16 + 8, surfaceY - DUNGEON_HEIGHT, chunkPos.z * 16 + 8),
        Rotation.getRandom(random),
        builder,
        random,
        context.chunkGenerator(),
        context.heightAccessor(),
        context.randomState());
  }

  /**
   * Picks the anchor height from the terrain around the dungeon center so the whole dungeon stays
   * buried, no matter whether the biome is a low plain or a high mountain.
   */
  private static int getSurfaceY(GenerationContext context) {
    ChunkPos chunkPos = context.chunkPos();
    int x = chunkPos.getMinBlockX() + 7;
    int z = chunkPos.getMinBlockZ() + 7;
    int first =
        context
            .chunkGenerator()
            .getFirstOccupiedHeight(
                x, z, Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    int second =
        context
            .chunkGenerator()
            .getFirstOccupiedHeight(
                x + 5, z, Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    int third =
        context
            .chunkGenerator()
            .getFirstOccupiedHeight(
                x, z + 5, Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    int lowest = Math.min(first, Math.min(second, third));
    int minY = context.heightAccessor().getMinBuildHeight() + 10;
    return Math.max(lowest, minY + DUNGEON_HEIGHT);
  }

  public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
    return onTopOfChunkCenter(
        context, Types.WORLD_SURFACE_WG, builder -> this.generatePieces(builder, context));
  }

  public StructureType<?> type() {
    return SkiesStructures.NATURE_DUNGEON.getType();
  }
}
