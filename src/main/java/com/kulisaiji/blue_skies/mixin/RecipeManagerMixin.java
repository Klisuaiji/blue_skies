package com.kulisaiji.blue_skies.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes Blue Skies recipes win over vanilla recipes when several recipes match the same input.
 *
 * <p>1.21.1 changed the recipe lookup generics: {@code RecipeManager#getRecipeFor} now takes a
 * {@code RecipeInput} instead of a {@code Container}, and the recipe type parameter is inferred
 * from the input rather than being fixed to {@code Container}. The injector is therefore expressed
 * with the wildcard-free {@code RecipeInput} bound and the target method is referenced by its
 * simple name so the refmap resolves the right overload.
 */
@Mixin(value = RecipeManager.class, remap = false)
/** Registers the Blue Skies recipe types with the vanilla recipe manager. */
public class RecipeManagerMixin {
  @ModifyReceiver(
      remap = false,
      at =
          @At(
              value = "INVOKE",
              target = "Ljava/util/stream/Stream;findFirst()Ljava/util/Optional;"),
      method =
          "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;")
  private <C extends RecipeInput, T extends Recipe<C>> Stream<RecipeHolder<T>> modifyFoundRecipes(
      Stream<RecipeHolder<T>> recipeStream) {
    List<RecipeHolder<T>> recipes = recipeStream.toList();
    if (recipes.size() > 1) {
      List<RecipeHolder<T>> blueSkiesRecipes =
          recipes.stream().filter(r -> r.id().getNamespace().equals("blue_skies")).toList();
      if (!blueSkiesRecipes.isEmpty()) {
        return blueSkiesRecipes.stream();
      }
    }

    return recipes.stream();
  }
}
