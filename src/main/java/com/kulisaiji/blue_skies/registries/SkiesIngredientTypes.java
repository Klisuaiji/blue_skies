package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.crafting.ingredient.ToolHandleIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

/**
 * Custom ingredient serializers.
 *
 * The alchemy recipes accept ingredients that vanilla's item-only ingredient cannot express.
 */
public final class SkiesIngredientTypes {
  public static final DeferredRegister<IngredientType<?>> REGISTRY =
      DeferredRegister.create(Keys.INGREDIENT_TYPES, BlueSkies.MODID);

  public static final DeferredHolder<IngredientType<?>, IngredientType<ToolHandleIngredient>>
      TOOL_HANDLES =
          REGISTRY.register(
              "tool_handles",
              () ->
                  new IngredientType<>(
                      ToolHandleIngredient.CODEC, ToolHandleIngredient.STREAM_CODEC));

  private SkiesIngredientTypes() {}
}
