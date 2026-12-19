package com.kulisaiji.blue_skies.world.structure;

import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Used to modify blocks placed by structure templates after processors run.
 */
@FunctionalInterface
public interface ModifyState
{
	ModifyState NOOP = (level, rand, pos, originalState) -> originalState;

	/**
	 * Modifies the passed state.
	 *
	 * @return The new block state to place, or null to prevent placement
	 */
	@Nullable
	BlockState modifyState(ServerLevelAccessor level, RandomSource rand, BlockPos pos, BlockState originalState);

	/** Attempts to merge the blockstate properties in "from" into "to". */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	static BlockState mergeStates(BlockState to, BlockState from)
	{
		BlockState state = to;
		for (Map.Entry<Property<?>, Comparable<?>> entry : from.getValues().entrySet())
		{
			Property property = entry.getKey();
			if (state.hasProperty(property))
				state = state.setValue(property, (Comparable) entry.getValue());
		}
		return state;
	}
}
