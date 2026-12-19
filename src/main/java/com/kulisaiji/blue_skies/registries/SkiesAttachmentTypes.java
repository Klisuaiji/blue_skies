package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.capability.SkiesPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

/**
 * The mod's data attachment types.
 *
 * <p>These replace the 1.16 capabilities: {@code SkiesPlayer} data lives here, serialised by the
 * attached serializer and copied on death so a player keeps their progression.
 */
public final class SkiesAttachmentTypes {
  public static final DeferredRegister<AttachmentType<?>> REGISTRY =
      DeferredRegister.create(Keys.ATTACHMENT_TYPES, BlueSkies.MODID);

  public static final DeferredHolder<AttachmentType<?>, AttachmentType<SkiesPlayer>> PLAYER_ATTACHMENT =
      REGISTRY.register(
          "player_attachment",
          () ->
              AttachmentType.builder(h -> new SkiesPlayer((Player) h))
                  .serialize(SkiesPlayer.Serializer.INSTANCE)
                  .copyOnDeath()
                  .build());

  private SkiesAttachmentTypes() {}
}
