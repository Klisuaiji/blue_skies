package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.world.structure.StructureAccessHelper;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevents structures from generating in dimensions outside their allowed filter. */
@Mixin(value = Structure.class, remap = false)
public class SkyStructureMixin {
  @Inject(at = @At("HEAD"), method = "generate", cancellable = true)
  private void checkDimension(
      RegistryAccess registryAccess,
      ChunkGenerator chunkGenerator,
      BiomeSource biomeSource,
      RandomState randomState,
      StructureTemplateManager templateManager,
      long levelSeed,
      ChunkPos chunkPos,
      int references,
      LevelHeightAccessor levelHeight,
      Predicate<Holder<Biome>> biomeTest,
      CallbackInfoReturnable<StructureStart> callback) {
    // 1.21.1 Structure#generate has no Holder<Structure>/ResourceKey<Level> arguments (they
    // were added in 1.21.4), so recover both from the registry and the height accessor.
    Optional<ResourceKey<Structure>> structureKey =
        registryAccess
            .registryOrThrow(Registries.STRUCTURE)
            .getResourceKey((Structure) (Object) this);

    ResourceKey<Level> dimension = resolveDimension(levelHeight);
    // Only reject when the dimension is actually known: a null dimension used to cancel every
    // structure in the world, including vanilla ones, whenever the height accessor was not a Level.
    if (dimension != null && !StructureAccessHelper.isValidDimension(structureKey, dimension)) {
      callback.setReturnValue(StructureStart.INVALID_START);
    }
  }

  private static ResourceKey<Level> resolveDimension(LevelHeightAccessor levelHeight) {
    if (levelHeight instanceof Level level) {
      return level.dimension();
    }
    if (levelHeight instanceof ServerLevelAccessor accessor) {
      return accessor.getLevel().dimension();
    }
    if (levelHeight instanceof ChunkAccessMixin.Access access) {
      LevelHeightAccessor parent = access.getHeightAccessor();
      if (parent != null && parent != levelHeight) {
        return resolveDimension(parent);
      }
    }
    return null;
  }
}
