package com.kulisaiji.blue_skies.items.tools;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.kulisaiji.blue_skies.compat.*;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesItemTags;
import com.kulisaiji.blue_skies.items.util.ICustomHandleItem;
import com.kulisaiji.blue_skies.items.util.IFalsiteItem;
import com.kulisaiji.blue_skies.items.util.ToolUtils;
import com.kulisaiji.blue_skies.registries.SkiesItems;
import com.kulisaiji.blue_skies.util.StringUtil;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class SkyShovelItem extends ShovelItem implements IFalsiteItem, ICustomHandleItem {
  private final float attackSpeed;
  private final float attackDamage;

  public SkyShovelItem(Tier tier, float attackDamageIn, float attackSpeedIn, Properties builder) {
    super(
        tier,
        builder.attributes(
            ToolUtils.toolAttributes(tier, (double) attackDamageIn, (double) attackSpeedIn)));
    this.attackSpeed = attackSpeedIn;
    this.attackDamage = attackDamageIn;
  }

  @OnlyIn(Dist.CLIENT)
  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> lore, TooltipFlag flagIn) {
    if (this == SkiesItems.horizonite_shovel) {
      lore.add(Component.literal(StringUtil.getAbilityText("gui.blue_skies.item.ability.smelt")));
    }
  }

  public int getMaxDamage(ItemStack stack) {
    return ToolUtils.getMaxDurability(this.getTier(), stack);
  }

  public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    if (stack.is(SkiesItemTags.HORIZONITE_TOOLS)) {
      target.setRemainingFireTicks(3);
    }

    return super.hurtEnemy(stack, target, attacker);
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
              this.attackDamage,
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
      multimap.put(
          Attributes.ATTACK_SPEED.value(),
          LegacyAttrs.modifier(
              LegacyAttrs.BASE_ATTACK_SPEED_UUID,
              "Weapon modifier",
              ToolUtils.getAttackSpeed(this.attackSpeed, stack),
              net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
    }

    return multimap;
  }

  public int getBarColor(ItemStack stack) {
    return this.falsiteBarColor(stack, super.getBarColor(stack));
  }

  public boolean isBarVisible(ItemStack stack) {
    return this.falsiteBarVisible(stack, super.isBarVisible(stack));
  }

  public int getBarWidth(ItemStack stack) {
    return this.falsiteBarWidth(stack, super.getBarWidth(stack));
  }
}
