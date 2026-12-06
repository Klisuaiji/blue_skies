package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.asm_hooks.BossHealthOverlayHooks;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders the Blue Skies boss bar additions on top of the vanilla boss health overlay.
 *
 * <p>1.21.1 keeps {@code BossHealthOverlay#render(GuiGraphics)} and the {@code events} field, so
 * the injection point is unchanged.
 */
@Mixin(value = BossHealthOverlay.class, remap = false)
/** Draws the custom boss bars used by the Blue Skies dungeon bosses. */
public class BossHealthOverlayMixin {
  @Final @Shadow private Minecraft minecraft;
  @Final @Shadow private Map<UUID, LerpingBossEvent> events;

  @Inject(at = @At("TAIL"), method = "render", cancellable = true)
  private void displayBossbar(GuiGraphics graphics, CallbackInfo callback) {
    BossHealthOverlayHooks.render(this.minecraft, this.events, graphics);
  }
}
