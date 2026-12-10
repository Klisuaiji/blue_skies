package com.kulisaiji.blue_skies.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws a bag on the player's hip. Without a bespoke model this reuses the item's own baked model,
 * which keeps every Blue Skies bag visible on the belt without extra assets.
 */
@OnlyIn(Dist.CLIENT)
final class BeltBagCurioRenderer implements ICurioRenderer {
  @Override
  public <T extends LivingEntity, M extends EntityModel<T>> void render(
      ItemStack stack,
      SlotContext slotContext,
      PoseStack poseStack,
      RenderLayerParent<T, M> renderLayerParent,
      MultiBufferSource buffer,
      int light,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch) {
    LivingEntity entity = slotContext.entity();
    if (entity == null) {
      return;
    }

    poseStack.pushPose();
    ICurioRenderer.translateIfSneaking(poseStack, entity);
    ICurioRenderer.rotateIfSneaking(poseStack, entity);

    // Right hip, slightly behind the torso so the bag reads as hanging from the belt.
    poseStack.translate(0.19F, 0.62F, 0.08F);
    poseStack.mulPose(Axis.YP.rotationDegrees(12.0F));
    poseStack.mulPose(Axis.ZP.rotationDegrees(6.0F));
    poseStack.scale(0.55F, 0.55F, 0.55F);

    Minecraft.getInstance()
        .getItemRenderer()
        .renderStatic(
            stack,
            ItemDisplayContext.FIXED,
            light,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            buffer,
            entity.level(),
            entity.getId());

    poseStack.popPose();
  }
}
