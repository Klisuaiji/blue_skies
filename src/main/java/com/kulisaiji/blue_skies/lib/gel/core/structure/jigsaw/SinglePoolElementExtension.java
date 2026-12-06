package com.kulisaiji.blue_skies.lib.gel.core.structure.jigsaw;

import javax.annotation.Nullable;

import net.minecraft.world.level.levelgen.structure.StructurePiece;

public interface SinglePoolElementExtension
{
	void structure_gel$setPiece(@Nullable StructurePiece setPiece);
	
	@Nullable
	StructurePiece structure_gel$getPiece();
}
