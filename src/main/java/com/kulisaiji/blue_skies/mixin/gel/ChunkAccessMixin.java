package com.kulisaiji.blue_skies.mixin.gel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ChunkAccessMixin
{
	@Mixin(value = ChunkAccess.class, remap = false)
	public static interface Access
	{
		@Accessor(value = "levelHeightAccessor")
		public LevelHeightAccessor getHeightAccessor();
	}
}
