package com.kulisaiji.blue_skies.util;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** Helper methods for querying registry tags. */
public final class RegistryHelper {
  private RegistryHelper() {}

  public static <T> boolean isInTag(Registry<T> registry, TagKey<T> tagKey, T object) {
    Optional<ResourceKey<T>> key = registry.getResourceKey(object);
    if (key.isEmpty()) {
      return false;
    }
    Optional<Holder.Reference<T>> holder = registry.getHolder(key.get());
    if (holder.isEmpty()) {
      return false;
    }
    Optional<HolderSet.Named<T>> tag = registry.getTag(tagKey);
    return tag.isPresent() && tag.get().contains(holder.get());
  }

  public static <T> boolean isInTag(
      RegistryAccess registryAccess,
      ResourceKey<Registry<T>> registryKey,
      TagKey<T> tagKey,
      T object) {
    Optional<Registry<T>> registry = registryAccess.registry(registryKey);
    return registry.isPresent() && isInTag(registry.get(), tagKey, object);
  }
}
