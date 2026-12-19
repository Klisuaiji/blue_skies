package com.kulisaiji.blue_skies.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.util.Mth;
import org.joml.Vector3d;
import org.joml.Vector3f;

/** Small conversions from positions and vectors to block coordinates. */
public final class Positions {
  private Positions() {}

  public static BlockPos blockPos(Position pos) {
    return blockPos(pos.x(), pos.y(), pos.z());
  }

  public static BlockPos blockPos(Vector3f vec) {
    return blockPos(vec.x, vec.y, vec.z);
  }

  public static BlockPos blockPos(Vector3d vec) {
    return blockPos(vec.x, vec.y, vec.z);
  }

  public static BlockPos blockPos(double x, double y, double z) {
    return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
  }

  public static BlockPos blockPos(float x, float y, float z) {
    return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
  }

  public static BlockPos blockPos(long x, long y, long z) {
    return new BlockPos((int) x, (int) y, (int) z);
  }
}
