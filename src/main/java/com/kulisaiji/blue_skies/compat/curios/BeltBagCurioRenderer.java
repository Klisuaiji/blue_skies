package com.kulisaiji.blue_skies.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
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
 * Draws a belt-slot item on the wearer's right hip.
 *
 * <p>Curios hands the renderer a pose that sits in the entity root (camera relative) space, so the
 * item cannot simply be translated into place. The pose is moved onto the {@code body} model part
 * first - the same trick Twilight Forest uses for its charm renderers - which keeps the bag glued to
 * the torso while the player walks, sneaks and turns.
 *
 * <p>Offsets are in the body part's own units: y grows downwards from the shoulders and z points out
 * of the back, so a positive y with a negative z lands on the hip, clear of the leg.
 */
@OnlyIn(Dist.CLIENT)
final class BeltBagCurioRenderer implements ICurioRenderer {
  private static final float HIP_X = -0.20F;
  private static final float HIP_Y = 0.45F;
  private static final float HIP_Z = -0.32F;
  private static final float SCALE = 0.45F;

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
    if (entity == null || !(renderLayerParent.getModel() instanceof HumanoidModel<?> model)) {
      return;
    }

    poseStack.pushPose();
    ICurioRenderer.translateIfSneaking(poseStack, entity);
    ICurioRenderer.rotateIfSneaking(poseStack, entity);
    model.body.translateAndRotate(poseStack);

    poseStack.translate(HIP_X, HIP_Y, HIP_Z);
    poseStack.mulPose(Axis.YP.rotationDegrees(35.0F));
    poseStack.mulPose(Axis.ZP.rotationDegrees(8.0F));
    // The negative Y and Z scales cancel the entity-space mirroring inherited from the model part.
    poseStack.scale(SCALE, -SCALE, -SCALE);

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
