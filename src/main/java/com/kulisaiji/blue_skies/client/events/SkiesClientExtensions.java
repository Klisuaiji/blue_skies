package com.kulisaiji.blue_skies.client.events;

import com.kulisaiji.blue_skies.client.renders.SkiesBEWLR;
import com.kulisaiji.blue_skies.registries.SkiesItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = "blue_skies", value = Dist.CLIENT)
/** Skies Client Extensions. */
public final class SkiesClientExtensions {
  private SkiesClientExtensions() {}

  @SubscribeEvent
  public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    event.registerItem(
        new IClientItemExtensions() {
          @Override
          public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return SkiesBEWLR.INSTANCE;
          }
        },
        SkiesItems.bluebright_chest,
        SkiesItems.starlit_chest,
        SkiesItems.frostbright_chest,
        SkiesItems.lunar_chest,
        SkiesItems.dusk_chest,
        SkiesItems.maple_chest,
        SkiesItems.comet_chest);
  }
}
