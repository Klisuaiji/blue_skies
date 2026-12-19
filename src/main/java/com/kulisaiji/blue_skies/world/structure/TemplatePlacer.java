package com.kulisaiji.blue_skies.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Places a structure template with a per-placement {@link ModifyState} override.
 */
public final class TemplatePlacer
{
	private TemplatePlacer()
	{
	}

	public static boolean placeInWorld(StructureTemplate template, ServerLevelAccessor levelIn, BlockPos pos1, BlockPos pos2, StructurePlaceSettings placeSettings, RandomSource rand, int placeFlags, ModifyState stateModifier)
	{
		StructureSettingsData placeData = (StructureSettingsData) placeSettings;
		if (placeData.skies$isNatural())
			placeData.skies$setStateModifier(stateModifier);
		return template.placeInWorld(levelIn, pos1, pos2, placeSettings, rand, placeFlags);
	}
}
