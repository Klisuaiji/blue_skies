package com.kulisaiji.blue_skies.world.structure;

import com.kulisaiji.blue_skies.data.objects.tags.SkiesStructureTags;
import com.kulisaiji.blue_skies.util.RegistryHelper;
import java.util.Collection;
import java.util.Set;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Lookup helpers for generated structures, including the per-structure dimension whitelist used
 * by the gatekeeper houses and other mod structures.
 */
public final class StructureAccessHelper {
  private static final ConcurrentHashMap<ResourceKey<? extends Structure>, Set<ResourceKey<Level>>>
      STRUCTURE_DIM_FILTERS = new ConcurrentHashMap<>();

  private StructureAccessHelper() {}

  /** @return True if lake features should not generate inside the given structure. */
  public static boolean isLakeProof(RegistryAccess registryAccess, Structure structure) {
    Registry<Structure> registry = registryAccess.registryOrThrow(Registries.STRUCTURE);
    return RegistryHelper.isInTag(registry, SkiesStructureTags.LAKE_PROOF, structure);
  }

  /** @return True if the position lies within a generated piece of the given structure. */
  @SuppressWarnings("deprecation")
  public static boolean isInStructurePiece(
      ServerLevelAccessor levelAccessor, @Nullable Structure structure, BlockPos pos) {
    if (structure == null || !levelAccessor.hasChunkAt(pos)) {
      return false;
    }

    StructureManager manager = structureManager(levelAccessor);
    return manager != null && manager.getStructureWithPieceAt(pos, structure).isValid();
  }

  /** @return True if the position lies within a generated instance of the given structure. */
  @SuppressWarnings("deprecation")
  public static boolean isInStructure(
      ServerLevelAccessor levelAccessor, @Nullable Structure structure, BlockPos pos) {
    if (structure == null || !levelAccessor.hasChunkAt(pos)) {
      return false;
    }

    StructureManager manager = structureManager(levelAccessor);
    return manager != null && manager.getStructureAt(pos, structure).isValid();
  }

  @Nullable
  private static StructureManager structureManager(ServerLevelAccessor levelAccessor) {
    if (levelAccessor instanceof ServerLevel serverLevel) {
      return serverLevel.structureManager();
    }
    if (levelAccessor instanceof WorldGenRegion worldGenRegion) {
      return levelAccessor.getLevel().structureManager().forWorldGenRegion(worldGenRegion);
    }
    return null;
  }

  /** Variant of {@link ChunkGeneratorStructureState#hasStructureChunkInRange} for a structure tag. */
  public static boolean hasStructureChunkInRange(
      ChunkGeneratorStructureState chunkGenStructureState,
      TagKey<Structure> structureTag,
      RegistryAccess registryAccess,
      ChunkPos chunkPos,
      int radius) {
    var structures = registryAccess.lookupOrThrow(Registries.STRUCTURE).getOrThrow(structureTag);
    int chunkX = chunkPos.x;
    int chunkZ = chunkPos.z;
    for (var structure : structures) {
      for (var placement : chunkGenStructureState.getPlacementsForStructure(structure)) {
        for (int x = chunkX - radius; x <= chunkX + radius; x++) {
          for (int z = chunkZ - radius; z <= chunkZ + radius; z++) {
            if (placement.isStructureChunk(chunkGenStructureState, x, z)) {
              return true;
            }
          }
        }
      }
    }
    return false;
  }

  /** @return True if the structure has no filter, or the level key is in the filter. */
  public static boolean isValidDimension(
      Optional<? extends ResourceKey<? extends Structure>> structureKey, ResourceKey<Level> levelKey) {
    if (structureKey.isEmpty()) {
      return false;
    }
    Set<ResourceKey<Level>> dimKeys = STRUCTURE_DIM_FILTERS.get(structureKey.get());
    return dimKeys == null || dimKeys.isEmpty() || dimKeys.contains(levelKey);
  }

  /** Restricts a structure to the given dimensions. */
  public static void addValidDimensions(
      ResourceKey<? extends Structure> structureKey, Collection<ResourceKey<Level>> levelKeys) {
    STRUCTURE_DIM_FILTERS
        .computeIfAbsent(structureKey, key -> ConcurrentHashMap.newKeySet())
        .addAll(levelKeys);
  }
}
