package com.legacy.blue_skies.client.renders.entities.passive;

import com.legacy.blue_skies.BlueSkies;
import com.legacy.blue_skies.client.init.SkiesRenderRefs;
import com.legacy.blue_skies.client.models.entities.passive.fish.HorizofinTunidModel;
import com.legacy.blue_skies.entities.passive.fish.HorizofinTunidEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HorizofinTunidRenderer<T extends HorizofinTunidEntity>
    extends MobRenderer<T, HorizofinTunidModel<T>> {
  private static final ResourceLocation TEXTURE =
      BlueSkies.locate("textures/entity/fish/horizofin_tunid.png");

  public HorizofinTunidRenderer(Context context) {
    super(
        context, new HorizofinTunidModel(context.bakeLayer(SkiesRenderRefs.HORIZOFIN_TUNID)), 0.5F);
  }

  protected void scale(T entityIn, PoseStack matrixStackIn, float partialTicks) {}

  public ResourceLocation getTextureLocation(T entity) {
    return TEXTURE;
  }

  // 1.21.1 appended a float scale argument to LivingEntityRenderer#setupRotations.
  protected void setupRotations(
      T entityLiving,
      PoseStack matrixStackIn,
      float ageInTicks,
      float rotationYaw,
      float partialTicks,
      float scale) {
    super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks, scale);
    float f = 4.3F * Mth.sin(0.6F * ageInTicks);
    matrixStackIn.mulPose(Axis.YP.rotationDegrees(f));
    if (!entityLiving.isInWater()) {
      matrixStackIn.translate(0.1F, 0.1F, -0.1F);
      matrixStackIn.mulPose(Axis.ZP.rotationDegrees(90.0F));
    }
  }
}
