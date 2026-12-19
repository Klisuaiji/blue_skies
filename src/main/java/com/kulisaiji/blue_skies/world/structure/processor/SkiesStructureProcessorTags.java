package com.kulisaiji.blue_skies.world.structure.processor;

import com.kulisaiji.blue_skies.BlueSkies;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Block tags consumed by the structure processors. */
public final class SkiesStructureProcessorTags
{
	/** Legacy invisible filler blocks that may remain in older dungeon templates. */
	public static final TagKey<Block> LEGACY_FILLER = TagKey.create(Registries.BLOCK, BlueSkies.locate("legacy_filler"));

	private SkiesStructureProcessorTags()
	{
	}
}
