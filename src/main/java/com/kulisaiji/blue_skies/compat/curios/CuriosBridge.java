package com.kulisaiji.blue_skies.compat.curios;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.items.arcs.IArcItem;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesItems;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** The only class that touches Curios types. Loaded solely when Curios is installed. */
final class CuriosBridge {
  /** Arcs are worn on the arm, so they belong in the bracelet slot; ring slots also accepted. */
  private static final String BRACELET_SLOT = SlotTypePreset.BRACELET.getIdentifier();
  private static final String RING_SLOT = SlotTypePreset.RING.getIdentifier();
  private static final String BELT_SLOT = SlotTypePreset.BELT.getIdentifier();
  private static final Set<String> ARC_SLOTS = Set.of(BRACELET_SLOT, RING_SLOT);
  private static final Set<String> BELT_SLOTS = Set.of(BELT_SLOT);
  private static final ArcCurioItem ARC_HANDLER = new ArcCurioItem();
  private static final BeltCurioItem BELT_HANDLER = new BeltCurioItem();

  private CuriosBridge() {}

  /** Every bag-like item that should hang from the player's belt. */
  static List<Item> beltItems() {
    Set<Item> items = new LinkedHashSet<>();
    items.add(SkiesBlocks.bag_of_spoils.asItem());
    items.add(SkiesItems.loot_bag);
    items.add(SkiesItems.loot_bag_summoner);
    items.add(SkiesItems.loot_bag_alchemist);
    items.add(SkiesItems.loot_bag_starlit_crusher);
    items.add(SkiesItems.loot_bag_arachnarch);
    return new ArrayList<>(items);
  }

  static void register() {
    List<Item> arcs =
        List.of(
            SkiesItems.ethereal_arc,
            SkiesItems.dusk_arc,
            SkiesItems.nature_arc,
            SkiesItems.poison_arc,
            SkiesItems.aquatic_arc,
            SkiesItems.life_arc,
            SkiesItems.runic_arc);
    for (Item arc : arcs) {
      CuriosApi.registerCurio(arc, ARC_HANDLER);
    }

    for (Item bag : beltItems()) {
      CuriosApi.registerCurio(bag, BELT_HANDLER);
    }

    BlueSkies.LOGGER.info(
        "Curios detected: {} Arcs (bracelet/ring) and {} bags (belt) registered as Curios.",
        arcs.size(),
        beltItems().size());
  }

  /** Client-only: draw the belt bags on the player model. */
  static void registerClientRenderers() {
    for (Item bag : beltItems()) {
      CuriosRendererRegistry.register(bag, BeltBagCurioRenderer::new);
    }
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
              for (String slotType : List.of(BRACELET_SLOT, RING_SLOT)) {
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
    return getEquippedStacks(player, true);
  }

  static List<ItemStack> getEquippedStacks(Player player, boolean arcsOnly) {
    return CuriosApi.getCuriosInventory(player)
        .map(
            inventory -> {
              List<ItemStack> stacks = new ArrayList<>();
              for (ICurioStacksHandler handler : inventory.getCurios().values()) {
                IItemHandlerModifiable slots = handler.getStacks();
                for (int slot = 0; slot < slots.getSlots(); slot++) {
                  ItemStack stack = slots.getStackInSlot(slot);
                  if (!stack.isEmpty() && (!arcsOnly || stack.getItem() instanceof IArcItem)) {
                    stacks.add(stack);
                  }
                }
              }
              return stacks;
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
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
      return ARC_SLOTS.contains(slotContext.identifier());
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
      return addSlotTooltip(tooltip, ARC_SLOTS);
    }

    @Override
    public List<Component> getSlotsTooltip(List<Component> tooltip, ItemStack stack) {
      return addSlotTooltip(tooltip, ARC_SLOTS);
    }
  }

  /** Bags simply hang on the belt: they are cosmetic there and never tick. */
  private static final class BeltCurioItem implements ICurioItem {
    @Override
    public boolean hasCurioCapability(ItemStack stack) {
      return beltItems().contains(stack.getItem());
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      return BELT_SLOTS.contains(slotContext.identifier());
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
      return BELT_SLOTS.contains(slotContext.identifier());
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
      return true;
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
      return new ICurio.SoundInfo(
          net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
    }

    @Override
    public List<Component> getSlotsTooltip(
        List<Component> tooltip, Item.TooltipContext context, ItemStack stack) {
      return addSlotTooltip(tooltip, BELT_SLOTS);
    }

    @Override
    public List<Component> getSlotsTooltip(List<Component> tooltip, ItemStack stack) {
      return addSlotTooltip(tooltip, BELT_SLOTS);
    }
  }

  private static List<Component> addSlotTooltip(List<Component> tooltip, Set<String> slots) {
    // Curios hands us an immutable list, so a copy has to be built instead of appending in place.
    List<Component> lines = new ArrayList<>(tooltip);
    for (String slotType : slots) {
      Component slot = Component.translatable("curios.identifier." + slotType);
      if (!lines.contains(slot)) {
        lines.add(slot);
      }
    }
    return lines;
  }
}
