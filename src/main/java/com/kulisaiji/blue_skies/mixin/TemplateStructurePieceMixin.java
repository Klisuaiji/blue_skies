package com.kulisaiji.blue_skies.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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

@Mixin(value = TemplateStructurePiece.class, remap = false)
public class TemplateStructurePieceMixin
{
	// At head, modify the place settings to have ModifyState stored within. This gets used by StructureTemplate when processing blocks.
	@Inject(at = @At(value = "HEAD"), method = "postProcess")
	private void modifySettingsHook(WorldGenLevel level, StructureManager structureMananger, ChunkGenerator chunkGen, RandomSource rand, BoundingBox bounds, ChunkPos chunkPos, BlockPos pos, CallbackInfo callback)
	{
		TemplateStructurePiece me = (TemplateStructurePiece) (Object) this;
		if (me instanceof ModifyState stateModifier)
		{
			((StructureSettingsData) me.placeSettings()).skies$setStateModifier(stateModifier);
		}
	}
}
