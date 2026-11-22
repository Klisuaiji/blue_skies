package com.legacy.blue_skies.crafting.ingredient;

import com.legacy.blue_skies.data.BlueSkiesData;
import com.legacy.blue_skies.registries.SkiesIngredientTypes;
import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

public class ToolHandleIngredient implements ICustomIngredient {
   public static final ToolHandleIngredient INSTANCE = new ToolHandleIngredient();
   public static final MapCodec<ToolHandleIngredient> CODEC = MapCodec.unit(INSTANCE);
   public static final StreamCodec<RegistryFriendlyByteBuf, ToolHandleIngredient> STREAM_CODEC = StreamCodec.unit(INSTANCE);

   private ToolHandleIngredient() {
   }

   @Override
   public boolean test(ItemStack stack) {
      return BlueSkiesData.TOOL_HANDLE_TYPES.hasHandle(stack.getItem());
   }

   @Override
   public Stream<ItemStack> getItems() {
      return BlueSkiesData.TOOL_HANDLE_TYPES.getData().keySet().stream().<ItemStack>map(ItemStack::new);
   }

   @Override
   public boolean isSimple() {
      return true;
   }

   @Override
   public IngredientType<?> getType() {
      return SkiesIngredientTypes.TOOL_HANDLES.get();
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof ToolHandleIngredient;
   }

   @Override
   public int hashCode() {
      return ToolHandleIngredient.class.hashCode();
   }
}
