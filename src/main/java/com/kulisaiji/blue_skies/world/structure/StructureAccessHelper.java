package com.kulisaiji.blue_skies.world.structure;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Nullable;

import com.kulisaiji.blue_skies.data.objects.tags.SkiesStructureTags;
import com.kulisaiji.blue_skies.registries.core.RegistryHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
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
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Helper methods for querying configured structure instances and dimension filters.
 */
public class StructureAccessHelper
{
	/** @return True if lake features should not generate inside the given structure. */
	public static boolean isLakeProof(RegistryAccess registryAccess, Structure structure)
	{
		Registry<Structure> registry = registryAccess.registryOrThrow(Registries.STRUCTURE);
		return RegistryHelper.isInTag(registry, SkiesStructureTags.LAKE_PROOF, structure);
	}

	/** @return True if the position lies within a generated instance of the given structure. */
	@SuppressWarnings("deprecation")
	public static boolean isInStructurePiece(ServerLevelAccessor levelAccessor, Structure structure, BlockPos pos)
	{
		if (levelAccessor.hasChunkAt(pos))
		{
			StructureManager structureManager = levelAccessor instanceof ServerLevel sl ? sl.structureManager() : levelAccessor instanceof WorldGenRegion wg ? levelAccessor.getLevel().structureManager().forWorldGenRegion(wg) : null;
			return structureManager != null && structureManager.getStructureWithPieceAt(pos, structure).isValid();
		}
		return false;
	}

	public static boolean isInStructurePiece(ServerLevelAccessor levelAccessor, StructureType<?> type, BlockPos pos)
	{
		return levelAccessor.registryAccess().registryOrThrow(Registries.STRUCTURE).stream().filter(s -> type.equals(s.type())).anyMatch(s -> isInStructurePiece(levelAccessor, s, pos));
	}

	/** @return True if the position lies within a generated instance of the given structure. */
	@SuppressWarnings("deprecation")
	public static boolean isInStructure(ServerLevelAccessor levelAccessor, Structure structure, BlockPos pos)
	{
		if (levelAccessor.hasChunkAt(pos))
		{
			StructureManager structureManager = levelAccessor instanceof ServerLevel sl ? sl.structureManager() : levelAccessor instanceof WorldGenRegion wg ? levelAccessor.getLevel().structureManager().forWorldGenRegion(wg) : null;
			return structureManager != null && structureManager.getStructureAt(pos, structure).isValid();
		}
		return false;
	}

	public static boolean isInStructure(ServerLevelAccessor levelAccessor, StructureType<?> type, BlockPos pos)
	{
		return levelAccessor.registryAccess().registryOrThrow(Registries.STRUCTURE).stream().filter(s -> type.equals(s.type())).anyMatch(s -> isInStructure(levelAccessor, s, pos));
	}

	/** Variant of {@link ChunkGeneratorStructureState#hasStructureChunkInRange} for a structure tag. */
	public static boolean hasStructureChunkInRange(ChunkGeneratorStructureState chunkGenStructureState, TagKey<Structure> structureTag, RegistryAccess registryAccess, ChunkPos chunkPos, int radius)
	{
		return hasStructureChunkInRange(chunkGenStructureState, registryAccess.lookupOrThrow(Registries.STRUCTURE).getOrThrow(structureTag), chunkPos, radius);
	}

	public static boolean hasStructureChunkInRange(ChunkGeneratorStructureState chunkGenStructureState, HolderSet<Structure> structures, ChunkPos chunkPos, int radius)
	{
		for (var structure : structures)
		{
			if (hasStructureChunkInRange(chunkGenStructureState, structure, chunkPos, radius))
				return true;
		}
		return false;
	}

	public static boolean hasStructureChunkInRange(ChunkGeneratorStructureState chunkGenStructureState, Holder<Structure> structure, ChunkPos chunkPos, int radius)
	{
		int chunkX = chunkPos.x;
		int chunkZ = chunkPos.z;
		for (var placement : chunkGenStructureState.getPlacementsForStructure(structure))
		{
			for (int x = chunkX - radius; x <= chunkX + radius; x++)
			{
				for (int z = chunkZ - radius; z <= chunkZ + radius; z++)
				{
					if (placement.isStructureChunk(chunkGenStructureState, x, z))
						return true;
				}
			}
		}
		return false;
	}

	private static final Map<ResourceKey<? extends Structure>, Set<ResourceKey<Level>>> STRUCTURE_DIM_FILTERS = new HashMap<>();

	/** @return True if the structure has no filter, an empty filter, or the level key is in the filter. */
	public static boolean isValidDimension(Optional<? extends ResourceKey<? extends Structure>> structureKey, ResourceKey<Level> levelKey)
	{
		if (structureKey.isPresent())
		{
			Set<ResourceKey<Level>> dimKeys = STRUCTURE_DIM_FILTERS.get(structureKey.get());
			return dimKeys == null || dimKeys.isEmpty() || dimKeys.contains(levelKey);
		}
		return false;
	}

	public static void addValidDimensions(ResourceKey<? extends Structure> structureKey, Collection<ResourceKey<Level>> levelKeys)
	{
		synchronized (STRUCTURE_DIM_FILTERS)
		{
			STRUCTURE_DIM_FILTERS.computeIfAbsent(structureKey, k -> new HashSet<>()).addAll(levelKeys);
		}
	}

	@Nullable
	public static Set<ResourceKey<Level>> setValidDimensions(ResourceKey<? extends Structure> structureKey, Collection<ResourceKey<Level>> levelKeys)
	{
		synchronized (STRUCTURE_DIM_FILTERS)
		{
			return STRUCTURE_DIM_FILTERS.put(structureKey, new HashSet<>(levelKeys));
		}
	}
}
