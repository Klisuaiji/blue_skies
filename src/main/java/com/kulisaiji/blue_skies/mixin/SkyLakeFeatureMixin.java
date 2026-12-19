package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.world.structure.StructureAccessHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevents lakes from carving through structures marked as lake-proof. */
@SuppressWarnings("deprecation")
@Mixin(value = LakeFeature.class, remap = false)
public class SkyLakeFeatureMixin {
  @Inject(
      at =
          @At(
              value = "INVOKE_ASSIGN",
              target = "Lnet/minecraft/core/BlockPos;below(I)Lnet/minecraft/core/BlockPos;"),
      method = "place",
      cancellable = true)
  private void checkForStructures(
      FeaturePlaceContext<LakeFeature.Configuration> context,
      CallbackInfoReturnable<Boolean> callback) {
    ChunkPos chunkPos = new ChunkPos(context.origin());
    boolean startsLakeProofStructure =
        !context
            .level()
            .getLevel()
            .structureManager()
            .startsForStructure(
                chunkPos, s -> StructureAccessHelper.isLakeProof(context.level().registryAccess(), s))
            .isEmpty();
    if (startsLakeProofStructure) {
      callback.setReturnValue(false);
    }
  }
}
