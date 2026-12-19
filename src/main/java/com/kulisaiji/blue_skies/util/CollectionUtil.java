package com.kulisaiji.blue_skies.util;

import java.util.HashMap;
import java.util.Map;

/** Small collection helpers still used by the mod. */
public final class CollectionUtil {
  private CollectionUtil() {}

  /**
   * Creates a new mutable map containing the supplied key/value pairs.
   *
   * @throws ClassCastException If an object in {@code keysAndValues} has the wrong type
   * @throws ArrayIndexOutOfBoundsException If {@code keysAndValues} has an odd number of entries
   */
  @SuppressWarnings("unchecked")
  public static <K, V> Map<K, V> mapOf(
      K key, V value, Object... keysAndValues)
      throws ClassCastException, ArrayIndexOutOfBoundsException {
    Map<K, V> map = new HashMap<>((keysAndValues.length / 2) + 1);
    map.put(key, value);
    for (int i = 0; i < keysAndValues.length; i += 2) {
      map.put((K) keysAndValues[i], (V) keysAndValues[i + 1]);
    }
    return map;
  }
}
