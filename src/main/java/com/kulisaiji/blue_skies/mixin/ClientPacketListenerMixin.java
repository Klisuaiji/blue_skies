package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.data.objects.tags.SkiesEntityTags;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Shows the Blue Skies "boss grab" tooltip when the player is taken hostage by a Blue Skies boss.
 *
 * <p>1.21.1 keeps {@code ClientPacketListener#handleSetEntityPassengersPacket}, and the vehicle
 * entity is still resolved into the second local slot before the passengers are applied, so the
 * original capture point still matches.
 */
@Mixin(value = ClientPacketListener.class, remap = false)
/**
 * Forces a client-side collision refresh when entity passengers change, keeping mounts and riders
 * in sync.
 */
public class ClientPacketListenerMixin {
  private static Entity blue_skies$lastRidden;

  @ModifyVariable(at = @At("STORE"), method = "handleSetEntityPassengersPacket", index = 2)
  private Entity modify$entity(Entity entity) {
    blue_skies$lastRidden = entity;
    return entity;
  }

  @ModifyArg(
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"),
      method = "handleSetEntityPassengersPacket")
  private String modify$pKey(String pKey) {
    return blue_skies$lastRidden != null
            && blue_skies$lastRidden.getType().is(SkiesEntityTags.BOSSES)
        ? "gui.blue_skies.tooltip.boss_grab"
        : pKey;
  }
}
