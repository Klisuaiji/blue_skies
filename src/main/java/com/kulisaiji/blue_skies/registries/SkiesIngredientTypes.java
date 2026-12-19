package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.crafting.ingredient.ToolHandleIngredient;
import com.kulisaiji.blue_skies.registries.core.RegistrarHolder;
import com.kulisaiji.blue_skies.registries.core.Registrar.Static;
import com.kulisaiji.blue_skies.registries.core.RegistrarHandler;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

/**
 * Custom ingredient serializers.
 *
 * The alchemy recipes accept ingredients that vanilla's item-only ingredient cannot express.
 */
@RegistrarHolder
public class SkiesIngredientTypes {
  public static final RegistrarHandler<IngredientType<?>> HANDLER =
      RegistrarHandler.getOrCreate(Keys.INGREDIENT_TYPES, "blue_skies");
  public static final Static<IngredientType<ToolHandleIngredient>> TOOL_HANDLES =
      HANDLER.createStatic(
          "tool_handles",
          () ->
              new IngredientType<>(ToolHandleIngredient.CODEC, ToolHandleIngredient.STREAM_CODEC));
}
