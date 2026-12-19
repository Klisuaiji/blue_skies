package com.kulisaiji.blue_skies.util;

import net.minecraft.util.RandomSource;

/** Random and interpolation helpers used by particles, sounds and effects. */
public final class LogicUtil {
  private LogicUtil() {}

  /** Returns {@code original} plus or minus a random value in {@code [0, range]}. */
  public static double plusOrMinus(double original, double range, RandomSource rand) {
    double value = range * rand.nextDouble();
    return rand.nextBoolean() ? original + value : original - value;
  }

  /** Returns a random value in {@code [-degree, degree]}. */
  public static double plusOrMinus(double degree, RandomSource rand) {
    return plusOrMinus(0.0, degree, rand);
  }

  /** Returns {@code original} plus or minus a random value in {@code [0, range]}. */
  public static float plusOrMinus(float original, float range, RandomSource rand) {
    float value = range * rand.nextFloat();
    return rand.nextBoolean() ? original + value : original - value;
  }

  /** Returns a random value in {@code [-degree, degree]}. */
  public static float plusOrMinus(float degree, RandomSource rand) {
    return plusOrMinus(0.0F, degree, rand);
  }

  /** Returns {@code original} plus or minus a random integer in {@code [0, range]}. */
  public static int plusOrMinus(int original, int range, RandomSource rand) {
    int value = rand.nextInt(range + 1);
    return rand.nextBoolean() ? original + value : original - value;
  }

  /** Returns a random integer in {@code [-degree, degree]}. */
  public static int plusOrMinus(int degree, RandomSource rand) {
    return plusOrMinus(0, degree, rand);
  }

  public static int bind(int min, int value, int max) {
    return Math.max(min, Math.min(value, max));
  }

  public static float bind(float min, float value, float max) {
    return Math.max(min, Math.min(value, max));
  }

  public static double bind(double min, double value, double max) {
    return Math.max(min, Math.min(value, max));
  }

  /** Converts {@code oldValue} from one range into the matching value in another range. */
  public static double convertToNewRange(
      double oldValue, double oldMin, double oldMax, double newMin, double newMax) {
    return (oldValue - oldMin) / (oldMax - oldMin) * (newMax - newMin) + newMin;
  }
}
