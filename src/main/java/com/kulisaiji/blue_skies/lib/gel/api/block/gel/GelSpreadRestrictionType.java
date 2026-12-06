package com.kulisaiji.blue_skies.lib.gel.api.block.gel;

import com.mojang.serialization.MapCodec;

public interface GelSpreadRestrictionType
{
	MapCodec<? extends GelSpreadRestriction> codec();
}
