package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.capability.SkiesPlayer;
import com.kulisaiji.blue_skies.lib.gel.api.registry.RegistrarHolder;
import com.kulisaiji.blue_skies.lib.gel.api.registry.registrar.Registrar.Static;
import com.kulisaiji.blue_skies.lib.gel.api.registry.registrar.RegistrarHandler;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

/**
 * The mod's data attachment types.
 *
 * <p>These replace the 1.16 capabilities: {@code SkiesPlayer} data lives here, serialised by the
 * attached serializer and copied on death so a player keeps their progression.
 */
@RegistrarHolder
public class SkiesAttachmentTypes {
  public static final RegistrarHandler<AttachmentType<?>> HANDLER =
      RegistrarHandler.getOrCreate(Keys.ATTACHMENT_TYPES, "blue_skies");
  public static final Static<AttachmentType<SkiesPlayer>> PLAYER_ATTACHMENT =
      HANDLER.createStatic(
          "player_attachment",
          () ->
              AttachmentType.builder(h -> new SkiesPlayer((Player) h))
                  .serialize(SkiesPlayer.Serializer.INSTANCE)
                  .copyOnDeath()
                  .build());
}
