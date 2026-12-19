package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.world.structure.ModifyState;
import com.kulisaiji.blue_skies.world.structure.StructureSettingsData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Transfers a piece's {@link ModifyState} override into its placement settings before placing. */
@Mixin(value = TemplateStructurePiece.class, remap = false)
public class TemplateStructurePieceMixin {
  @Inject(at = @At("HEAD"), method = "postProcess")
  private void modifySettingsHook(
      WorldGenLevel level,
      StructureManager structureManager,
      ChunkGenerator chunkGenerator,
      RandomSource random,
      BoundingBox bounds,
      ChunkPos chunkPos,
      BlockPos pos,
      CallbackInfo callback) {
    TemplateStructurePiece piece = (TemplateStructurePiece) (Object) this;
    if (piece instanceof ModifyState stateModifier) {
      ((StructureSettingsData) piece.placeSettings()).skies$setStateModifier(stateModifier);
    }
  }
}
