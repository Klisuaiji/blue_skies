package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.world.structure.StructureAccessHelper;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops /locate from returning structures that are not allowed in the current dimension. */
@Mixin(value = ChunkGenerator.class, remap = false)
public class SkyChunkGeneratorMixin {
  @Inject(at = @At("HEAD"), method = "findNearestMapStructure", cancellable = true)
  private void stopIfNotInDimension(
      ServerLevel serverLevel,
      HolderSet<Structure> structures,
      BlockPos origin,
      int radius,
      boolean skipKnownStructures,
      CallbackInfoReturnable<Pair<BlockPos, Holder<Structure>>> callback) {
    var levelKey = serverLevel.dimension();
    boolean anyValid =
        structures.stream()
            .map(Holder::unwrapKey)
            .anyMatch(structure -> StructureAccessHelper.isValidDimension(structure, levelKey));
    if (!anyValid) {
      callback.setReturnValue(null);
    }
  }
}
