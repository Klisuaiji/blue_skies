package com.legacy.blue_skies.items.tools;

import com.legacy.blue_skies.compat.*;
import com.legacy.blue_skies.data.objects.tags.SkiesItemTags;
import com.legacy.blue_skies.items.util.ICustomHandleItem;
import com.legacy.blue_skies.items.util.IFalsiteItem;
import com.legacy.blue_skies.items.util.ToolUtils;
import com.legacy.blue_skies.registries.SkiesItems;
import com.legacy.blue_skies.util.StringUtil;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class SkyPickaxeItem extends PickaxeItem implements IFalsiteItem, ICustomHandleItem {
   private final float attackSpeed;
   private final float attackDamage;

   public SkyPickaxeItem(Tier tier, int attackDamageIn, float attackSpeedIn, Properties builder) {
      super(tier, builder);
      this.attackSpeed = attackSpeedIn;
      this.attackDamage = attackDamageIn;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, Level worldIn, List<Component> lore, TooltipFlag flagIn) {
      if (this == SkiesItems.horizonite_pickaxe) {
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

   /**
    * 1.21.1 moved attribute modifiers from Item#getAttributeModifiers into the
    * ATTRIBUTE_MODIFIERS data component. NeoForge exposes a stack sensitive
    * getDefaultAttributeModifiers(ItemStack) which is used whenever the stack itself
    * carries no component, letting the handle (stick) still tweak the attack speed.
    */
   @Override
   public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
      return ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            LegacyAttrs.modifier(LegacyAttrs.BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", this.attackDamage + this.getTier().getAttackDamageBonus(), Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(
            Attributes.ATTACK_SPEED,
            LegacyAttrs.modifier(LegacyAttrs.BASE_ATTACK_SPEED_UUID, "Weapon modifier", ToolUtils.getAttackSpeed(this.attackSpeed, stack), Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .build();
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
