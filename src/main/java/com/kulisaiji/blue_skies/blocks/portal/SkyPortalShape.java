package com.kulisaiji.blue_skies.blocks.portal;

import com.kulisaiji.blue_skies.blocks.portal.BaseSkyPortalBlock.PortalSize;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class SkyPortalShape
{
	private final Direction.Axis axis;
	private final Direction rightDir;
	private final int numPortalBlocks;
	private final BlockPos bottomLeft;
	private final int height;
	private final int width;
	private final SkyPortalFinder logic;

	public SkyPortalShape(Direction.Axis axis, int portalBlocks, Direction rightDir, BlockPos bottomLeft, int width, int height, SkyPortalFinder logic)
	{
		this.axis = axis;
		this.numPortalBlocks = portalBlocks;
		this.rightDir = rightDir;
		this.bottomLeft = bottomLeft;
		this.width = width;
		this.height = height;
		this.logic = logic;
	}
	
	public int numberOfPortalBlocks()
	{
		return this.numPortalBlocks;
	}

	public boolean isValid()
	{
		PortalSize sizeRules = logic.sizeRules();
		return this.width >= sizeRules.minWidth() && this.width <= sizeRules.maxWidth() && this.height >= sizeRules.minHeight() && this.height <= sizeRules.maxHeight();
	}

	public void createPortalBlocks(LevelAccessor level)
	{
		BlockState blockstate = this.logic.portal.defaultBlockState().setValue(BaseSkyPortalBlock.AXIS, this.axis);
		BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1)).forEach(p -> level.setBlock(p, blockstate, 18));
	}

	public boolean isComplete()
	{
		return this.isValid() && this.numPortalBlocks == this.width * this.height;
	}
}
