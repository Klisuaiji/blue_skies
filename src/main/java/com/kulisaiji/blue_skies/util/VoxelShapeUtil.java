package com.kulisaiji.blue_skies.util;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Small VoxelShape rotation and mirror helpers. */
public final class VoxelShapeUtil {
  private VoxelShapeUtil() {}

  /**
   * Rotates a shape that faces north to face {@code newDir}.
   *
   * @param shape the source shape
   * @param newDir target facing
   * @return the rotated shape
   */
  public static VoxelShape rotate(VoxelShape shape, Direction newDir) {
    return rotate(shape, Direction.NORTH, newDir);
  }

  /**
   * Rotates a shape from {@code originalDir} to {@code newDir}.
   *
   * @param shape the source shape
   * @param originalDir the direction the shape currently faces
   * @param newDir the direction the shape should face
   * @return the rotated shape
   */
  public static VoxelShape rotate(VoxelShape shape, Direction originalDir, Direction newDir) {
    if (originalDir == newDir) {
      return shape;
    }

    VoxelShape[] newShape = {Shapes.empty()};
    shape.forAllBoxes(
        (x, y, z, a, b, c) -> {
          double i = 1 - c;
          double j = 1 - z;
          newShape[0] =
              Shapes.or(
                  newShape[0], Shapes.box(Math.min(i, j), y, x, Math.max(i, j), b, a));
        });
    return rotate(newShape[0], originalDir.getClockWise(), newDir);
  }

  /**
   * Mirrors a shape along the input axis.
   *
   * @param shape the source shape
   * @param axis mirror axis
   * @return the mirrored shape
   */
  public static VoxelShape mirror(VoxelShape shape, Axis axis) {
    VoxelShape[] newShape = {Shapes.empty()};
    switch (axis) {
      case X ->
          shape.forAllBoxes(
              (x, y, z, a, b, c) -> {
                double i = 1 - x;
                double j = 1 - a;
                newShape[0] =
                    Shapes.or(
                        newShape[0],
                        Shapes.box(Math.min(i, j), y, z, Math.max(i, j), b, c));
              });
      case Z ->
          shape.forAllBoxes(
              (x, y, z, a, b, c) -> {
                double i = 1 - z;
                double j = 1 - c;
                newShape[0] =
                    Shapes.or(
                        newShape[0],
                        Shapes.box(x, y, Math.min(i, j), a, b, Math.max(i, j)));
              });
      case Y ->
          shape.forAllBoxes(
              (x, y, z, a, b, c) -> {
                double i = 1 - y;
                double j = 1 - b;
                newShape[0] =
                    Shapes.or(
                        newShape[0],
                        Shapes.box(x, Math.min(i, j), z, a, Math.max(i, j), c));
              });
      default -> {
        // No change for an unknown axis.
      }
    }
    return newShape[0];
  }
}
