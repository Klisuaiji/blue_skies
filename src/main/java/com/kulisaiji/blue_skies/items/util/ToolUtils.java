package com.kulisaiji.blue_skies.items.util;

import com.kulisaiji.blue_skies.compat.*;
import com.kulisaiji.blue_skies.data.BlueSkiesData;
import com.kulisaiji.blue_skies.data.objects.ToolHandleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class ToolUtils {
  public static final String STICK_KEY = "Stick";

  /**
   * Builds the 1.21.1 item attribute component for a tool: total attack damage (base value plus
   * tier bonus) and attack speed as main-hand modifiers.
   */
  public static ItemAttributeModifiers toolAttributes(
      Tier tier, double attackDamage, double attackSpeed) {
    return ItemAttributeModifiers.builder()
        .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(
                Item.BASE_ATTACK_DAMAGE_ID,
                attackDamage + (double) tier.getAttackDamageBonus(),
                AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND)
        .add(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(
                Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND)
        .build();
  }

  public static float getAttackSpeed(float attackSpeed, ItemStack stack) {
    return attackSpeed * getStickType(stack).getAttackSpeedModifier();
  }

  public static float getAttackSpeed(float attackSpeed, Item stick) {
    return attackSpeed * BlueSkiesData.TOOL_HANDLE_TYPES.getHandle(stick).getAttackSpeedModifier();
  }

  public static int getMaxDurability(Tier tier, ItemStack stack) {
    return Math.round(tier.getUses() * getStickType(stack).getDurabilityModifier());
  }

  public static int getMaxDurability(int baseDurability, Item stick) {
    return Math.round(
        baseDurability * BlueSkiesData.TOOL_HANDLE_TYPES.getHandle(stick).getDurabilityModifier());
  }

  public static int getHandleColor(ItemStack stack) {
    return getStickType(stack).getColor();
  }

  public static float getProjectileDamage(float damage, Item stick) {
    return damage * BlueSkiesData.TOOL_HANDLE_TYPES.getHandle(stick).getProjectileDamageModifier();
  }

  public static ToolHandleType getStickType(ItemStack stack) {
    CompoundTag tag = LegacyNbt.get(stack);
    if (tag != null && tag.contains("Stick")) {
      String str = tag.getString("Stick");
      if (LegacyRL.isValid(str)) {
        return BlueSkiesData.TOOL_HANDLE_TYPES.getHandle(ResourceLocation.parse(str));
      }
    }

    return ToolHandleType.DEFAULT;
  }

  public static ItemStack setStickType(ItemStack stack, Item stick) {
    LegacyNbt.getOrCreate(stack)
        .putString("Stick", BlueSkiesData.TOOL_HANDLE_TYPES.getHandle(stick).getName());
    return stack;
  }
}
