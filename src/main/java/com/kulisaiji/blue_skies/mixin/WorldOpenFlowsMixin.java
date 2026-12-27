package com.kulisaiji.blue_skies.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses the "experimental features" confirmation for Blue Skies worlds.
 *
 * <p>1.21.1 derives a world's lifecycle from the number of registered level stems: adding the two
 * Blue Skies dimensions always yields {@link Lifecycle#experimental()}, so vanilla shows the
 * experimental warning on every newly created world and on every world load. The original 1.20.4
 * mod had no such warning. Restoring the original behaviour means running the creation callback
 * directly and reporting a stable lifecycle when checking world stem compatibility.
 */
@Mixin(value = WorldOpenFlows.class, remap = false)
public class WorldOpenFlowsMixin {
  @Inject(
      method =
          "confirmWorldCreation(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/worldselection/CreateWorldScreen;Lcom/mojang/serialization/Lifecycle;Ljava/lang/Runnable;Z)V",
      at = @At("HEAD"),
      cancellable = true)
  private static void blueSkies$skipExperimentalPrompt(
      net.minecraft.client.Minecraft minecraft,
      net.minecraft.client.gui.screens.worldselection.CreateWorldScreen screen,
      Lifecycle lifecycle,
      Runnable runnable,
      boolean skipConfirmation,
      CallbackInfo callback) {
    runnable.run();
    callback.cancel();
  }

  @Redirect(
      method =
          "openWorldCheckWorldStemCompatibility(Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;Lnet/minecraft/server/WorldStem;Lnet/minecraft/server/packs/repository/PackRepository;Ljava/lang/Runnable;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;"))
  private static Lifecycle blueSkies$stableLifecycle(WorldData worldData) {
    return Lifecycle.stable();
  }
}
