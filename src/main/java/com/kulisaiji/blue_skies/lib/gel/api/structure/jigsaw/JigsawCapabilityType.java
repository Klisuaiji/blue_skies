package com.kulisaiji.blue_skies.lib.gel.api.structure.jigsaw;

import com.mojang.serialization.MapCodec;

public interface JigsawCapabilityType<T extends JigsawCapability>
{
	MapCodec<T> codec();
}