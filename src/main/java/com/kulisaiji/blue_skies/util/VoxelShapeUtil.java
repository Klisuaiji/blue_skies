package com.kulisaiji.blue_skies.util;


import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Helper methods for dealing with VoxelShapes
 *
 * @author David
 */
public class VoxelShapeUtil
{
	/**
	 * Rotates the provider {@link VoxelShape} to the new direction, assuming it
	 * starts by facing north.
	 *
	 * @param shape
	 * @param newDir
	 * @return {@link VoxelShape}
	 */
	public static VoxelShape rotate(VoxelShape shape, Direction newDir)
	{
		return rotate(shape, Direction.NORTH, newDir);
	}

	/**
	 * Rotates the provided {@link VoxelShape} from one direction to the other.
	 *
	 * @param shape
	 * @param originalDir
	 * @param newDir
	 * @return {@link VoxelShape}
	 */
	public static VoxelShape rotate(VoxelShape shape, Direction originalDir, Direction newDir)
	{
		if (originalDir != newDir)
		{
			VoxelShape[] newShape = new VoxelShape[] { Shapes.empty() };
			shape.forAllBoxes((x, y, z, a, b, c) ->
			{
				double i = 1 - c;
				double j = 1 - z;
				newShape[0] = Shapes.or(newShape[0], Shapes.box(Math.min(i, j), y, x, Math.max(i, j), b, a));
			});
			return rotate(newShape[0], originalDir.getClockWise(), newDir);
		}
		return shape;
	}

	/**
	 * Mirrors the provided {@link VoxelShape} along the input axis.
	 *
	 * @param shape
	 * @param axis
	 * @return {@link VoxelShape}
	 */
	public static VoxelShape mirror(VoxelShape shape, Axis axis)
	{
		VoxelShape[] newShape = new VoxelShape[] { Shapes.empty() };
		switch (axis)
		{
		case X:
			shape.forAllBoxes((x, y, z, a, b, c) ->
			{
				double i = 1 - x;
				double j = 1 - a;
				newShape[0] = Shapes.or(newShape[0], Shapes.box(Math.min(i, j), y, z, Math.max(i, j), b, c));
			});
			break;
		case Z:
			shape.forAllBoxes((x, y, z, a, b, c) ->
			{
				double i = 1 - z;
				double j = 1 - c;
				newShape[0] = Shapes.or(newShape[0], Shapes.box(x, y, Math.min(i, j), a, b, Math.max(i, j)));
			});
			break;
		case Y:
			shape.forAllBoxes((x, y, z, a, b, c) ->
			{
				double i = 1 - y;
				double j = 1 - b;
				newShape[0] = Shapes.or(newShape[0], Shapes.box(x, Math.min(i, j), z, a, Math.max(i, j), c));
			});
			break;
		}
		return newShape[0];
	}
}
