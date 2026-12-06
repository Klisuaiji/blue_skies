package com.kulisaiji.blue_skies.items.tools.weapons;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.kulisaiji.blue_skies.compat.*;
import com.kulisaiji.blue_skies.items.tools.SkyShieldItem;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class SpikeShieldItem extends SkyShieldItem {
  public SpikeShieldItem(Properties builder) {
    super(builder);
  }

  public boolean hurtEnemy(ItemStack stack, LivingEntity p_77644_2_, LivingEntity user) {
    stack.hurtAndBreak(1, user, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    return true;
  }

  public Multimap<Attribute, AttributeModifier> getAttributeModifiers(
      EquipmentSlot equipmentSlot, ItemStack stack) {
    Multimap<Attribute, AttributeModifier> multimap = HashMultimap.create();
    if (equipmentSlot == EquipmentSlot.MAINHAND) {
      multimap.put(
          Attributes.ATTACK_DAMAGE.value(),
          LegacyAttrs.modifier(
              LegacyAttrs.BASE_ATTACK_DAMAGE_UUID,
              "Weapon modifier",
              5.0,
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
      multimap.put(
          Attributes.ATTACK_SPEED.value(),
          LegacyAttrs.modifier(
              LegacyAttrs.BASE_ATTACK_SPEED_UUID,
              "Speed modifier",
              -2.8F,
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
    }

    return multimap;
  }

  @Override
  public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
    return enchantment.is(Enchantments.SHARPNESS)
        || enchantment.is(Enchantments.SMITE)
        || enchantment.is(Enchantments.BANE_OF_ARTHROPODS)
        || enchantment.is(Enchantments.KNOCKBACK)
        || super.supportsEnchantment(stack, enchantment);
  }
}
