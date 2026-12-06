package com.kulisaiji.blue_skies.events;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.BlueSkiesGameRules;
import com.kulisaiji.blue_skies.capability.SkiesPlayer;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Keeps player behaviour inside the mod's own content within the limits set by the config.
 *
 * <p>Blue Skies' dungeons and landmarks are hand-built set pieces; the remaster protects them from
 * being carved apart unless {@code allow_structure_breaking} is turned on. Ordinary building
 * outside those structures is not affected.
 */
@EventBusSubscriber(modid = BlueSkies.MODID)
public final class SkiesProtectionEvents {

  private SkiesProtectionEvents() {}

  /**
   * Blocks breaking inside any structure that belongs to the {@code blue_skies} namespace.
   *
   * @param event the break event, cancelled when protection applies
   */
  @SubscribeEvent
  public static void onBlockBreak(BlockEvent.BreakEvent event) {
    Player player = event.getPlayer();
    if (player == null || player.isCreative() || !(event.getLevel() instanceof ServerLevel level)) {
      return;
    }

    if (BlueSkiesGameRules.allowStructureBreaking(level.getGameRules())) {
      return;
    }

    // Once the player has defeated a dimension's dungeon boss the set pieces are earned: allow the
    // ruins to be mined instead of permanently locking them behind "you may not break this".
    if (SkiesPlayer.getIfPresent(
        player,
        sky ->
            sky.getBrightProgression() >= 1 || sky.getDawnProgression() >= 1,
        () -> false)) {
      return;
    }

    BlockPos pos = event.getPos();
    Map<Structure, LongSet> structures = level.structureManager().getAllStructuresAt(pos);
    if (structures.isEmpty()) {
      return;
    }

    boolean protectedPosition =
        structures.keySet().stream()
            .anyMatch(
                structure -> {
                  ResourceLocation id =
                      level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(structure);
                  return id != null && BlueSkies.MODID.equals(id.getNamespace());
                });

    if (protectedPosition) {
      event.setCanceled(true);
      player.displayClientMessage(
          Component.translatable("gui.blue_skies.structure_protected"), true);
    }
  }
}
