package com.kulisaiji.blue_skies.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 1.20.4 ItemStack NBT API -> 1.21.1 data components.
 *
 * <p>{@link CustomData#copyTag()} returns a detached copy, so writing into it would silently lose
 * the data. Mutations therefore have to go through {@link CustomData#getUnsafe()}, which exposes
 * the tag actually stored in the component.
 */
public final class LegacyNbt {
  private LegacyNbt() {}

  public static CompoundTag get(ItemStack stack) {
    CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    return data.copyTag();
  }

  public static CompoundTag getOrCreate(ItemStack stack) {
    CompoundTag tag = new CompoundTag();
    CustomData data = stack.get(DataComponents.CUSTOM_DATA);
    if (data == null) {
      data = CustomData.of(tag);
      stack.set(DataComponents.CUSTOM_DATA, data);
    }

    return data.getUnsafe();
  }

  public static boolean hasTag(ItemStack stack) {
    return stack.has(DataComponents.CUSTOM_DATA);
  }

  public static void setTag(ItemStack stack, CompoundTag tag) {
    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
  }

  public static void removeTagKey(ItemStack stack, String key) {
    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(key));
  }
}
