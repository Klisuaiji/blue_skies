package com.kulisaiji.blue_skies.util;

import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;

/** Simple weighted holder used by the mod's loot and spawn tables. */
public class WeightedObject<T> implements WeightedEntry {
  private final T obj;
  private final Weight weight;

  public WeightedObject(T obj, int itemWeight) {
    this.weight = Weight.of(itemWeight);
    this.obj = obj;
  }

  public T get() {
    return this.obj;
  }

  public Weight getWeight() {
    return this.weight;
  }
}
