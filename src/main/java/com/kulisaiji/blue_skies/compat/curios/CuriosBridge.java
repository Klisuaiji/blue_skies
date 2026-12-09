package com.kulisaiji.blue_skies.compat.curios;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.items.arcs.IArcItem;
import com.kulisaiji.blue_skies.registries.SkiesItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotTypePreset;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** The only class that touches Curios types. Loaded solely when Curios is installed. */
final class CuriosBridge {
  /** Arcs are worn on the arm, so they belong in the bracelet slot; ring slots also accepted. */
  private static final String BRACELET_SLOT = SlotTypePreset.BRACELET.getIdentifier();
  private static final String RING_SLOT = SlotTypePreset.RING.getIdentifier();
  private static final java.util.Set<String> ARC_SLOTS =
      java.util.Set.of(BRACELET_SLOT, RING_SLOT);
  private static final ArcCurioItem ARC_HANDLER = new ArcCurioItem();

  private CuriosBridge() {}

  static void register() {
    CuriosApi.registerCurio(SkiesItems.ethereal_arc, ARC_HANDLER);
    CuriosApi.registerCurio(SkiesItems.dusk_arc, ARC_HANDLER);
    CuriosApi.registerCurio(SkiesItems.nature_arc, ARC_HANDLER);
    CuriosApi.registerCurio(SkiesItems.poison_arc, ARC_HANDLER);
    CuriosApi.registerCurio(SkiesItems.aquatic_arc, ARC_HANDLER);
    CuriosApi.registerCurio(SkiesItems.life_arc, ARC_HANDLER);
    CuriosApi.registerCurio(SkiesItems.runic_arc, ARC_HANDLER);
    BlueSkies.LOGGER.info("Curios detected: Blue Skies Arcs registered as Curios accessories.");
  }

  static boolean equip(ItemStack stack, Player player) {
    if (!(stack.getItem() instanceof IArcItem)) {
      return false;
    }

    return CuriosApi.getCuriosInventory(player)
        .map(
            inventory -> {
              if (CuriosApi.getCuriosHelper().findFirstCurio(player, stack.getItem()).isPresent()) {
                return false;
              }
              for (String slotType : java.util.List.of(BRACELET_SLOT, RING_SLOT)) {
                boolean equipped =
                    inventory
                        .getStacksHandler(slotType)
                        .map(
                            handler -> {
                              IItemHandlerModifiable slots = handler.getStacks();
                              for (int slot = 0; slot < slots.getSlots(); slot++) {
                                if (slots.getStackInSlot(slot).isEmpty()) {
                                  ItemStack toEquip = stack.split(1);
                                  inventory.setEquippedCurio(slotType, slot, toEquip);
                                  return true;
                                }
                              }
                              return false;
                            })
                        .orElse(false);
                if (equipped) {
                  return true;
                }
              }
              return false;
            })
        .orElse(false);
  }

  static List<ItemStack> getEquippedArcStacks(Player player) {
    return CuriosApi.getCuriosInventory(player)
        .map(
            inventory -> {
              List<ItemStack> arcs = new ArrayList<>();
              for (ICurioStacksHandler handler : inventory.getCurios().values()) {
                IItemHandlerModifiable slots = handler.getStacks();
                for (int slot = 0; slot < slots.getSlots(); slot++) {
                  ItemStack stack = slots.getStackInSlot(slot);
                  if (stack.getItem() instanceof IArcItem) {
                    arcs.add(stack);
                  }
                }
              }
              return arcs;
            })
        .orElseGet(List::of);
  }

  private static final class ArcCurioItem implements ICurioItem {
    @Override
    public boolean hasCurioCapability(ItemStack stack) {
      return stack.getItem() instanceof IArcItem;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      return stack.getItem() instanceof IArcItem
          && ARC_SLOTS.contains(slotContext.identifier())
          && CuriosApi.getCuriosHelper()
              .findFirstCurio(slotContext.entity(), stack.getItem())
              .isEmpty();
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
      return true;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
      if (!(stack.getItem() instanceof IArcItem arc)
          || !(slotContext.entity() instanceof Player player)) {
        return;
      }
      if (player.level().isClientSide()) {
        if (player instanceof LocalPlayer localPlayer) {
          arc.clientTick(stack, localPlayer);
        }
      } else if (player instanceof ServerPlayer serverPlayer) {
        arc.serverTick(stack, serverPlayer);
      }
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
      if (newStack.getItem() instanceof IArcItem arc
          && slotContext.entity() instanceof Player player) {
        arc.onEquip(newStack, player);
      }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
      ItemStack stack = !newStack.isEmpty() ? newStack : oldStack;
      if (stack.getItem() instanceof IArcItem arc
          && slotContext.entity() instanceof Player player) {
        arc.onUnequip(stack, player);
      }
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
      SoundEvent sound =
          stack.getItem() instanceof com.kulisaiji.blue_skies.items.arcs.ArcItem arc
              ? arc.getEquipSound()
              : net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC.value();
      return new ICurio.SoundInfo(sound, 1.0F, 1.0F);
    }

    @Override
    public List<Component> getSlotsTooltip(
        List<Component> tooltip, Item.TooltipContext context, ItemStack stack) {
      return addSlotTooltip(tooltip);
    }

    @Override
    public List<Component> getSlotsTooltip(List<Component> tooltip, ItemStack stack) {
      return addSlotTooltip(tooltip);
    }

    private List<Component> addSlotTooltip(List<Component> tooltip) {
      for (String slotType : ARC_SLOTS) {
        Component slot = Component.translatable("curios.identifier." + slotType);
        if (!tooltip.contains(slot)) {
          tooltip.add(slot);
        }
      }
      return tooltip;
    }
  }
}
