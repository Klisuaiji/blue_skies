package com.legacy.blue_skies.client.models.entities.hostile.boss;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class IllagerBossModel {
  public static MeshDefinition createMesh() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot();
    PartDefinition head =
        root.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F));
    head.addOrReplaceChild(
        "hat",
        CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.45F)),
        PartPose.ZERO);
    head.addOrReplaceChild(
        "nose",
        CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F),
        PartPose.offset(0.0F, -2.0F, 0.0F));
    root.addOrReplaceChild(
        "body",
        CubeListBuilder.create()
            .texOffs(16, 20)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
            .texOffs(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)),
        PartPose.offset(0.0F, 0.0F, 0.0F));
    PartDefinition arms =
        root.addOrReplaceChild(
            "arms",
            CubeListBuilder.create()
                .texOffs(44, 22)
                .addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(40, 38)
                .addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F));
    arms.addOrReplaceChild(
        "left_shoulder",
        CubeListBuilder.create()
            .texOffs(44, 22)
            .mirror()
            .addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F),
        PartPose.ZERO);
    root.addOrReplaceChild(
        "right_leg",
        CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
        PartPose.offset(-2.0F, 12.0F, 0.0F));
    root.addOrReplaceChild(
        "left_leg",
        CubeListBuilder.create()
            .texOffs(0, 22)
            .mirror()
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
        PartPose.offset(2.0F, 12.0F, 0.0F));
    root.addOrReplaceChild(
        "right_arm",
        CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
        PartPose.offset(-5.0F, 2.0F, 0.0F));
    root.addOrReplaceChild(
        "left_arm",
        CubeListBuilder.create()
            .texOffs(40, 46)
            .mirror()
            .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
        PartPose.offset(5.0F, 2.0F, 0.0F));
    return mesh;
  }

  public static LayerDefinition createBodyLayer(boolean beard) {
    MeshDefinition mesh = createMesh();
    if (beard) {
      mesh.getRoot()
          .getChild("head")
          .addOrReplaceChild(
              "beard",
              CubeListBuilder.create()
                  .texOffs(58, 52)
                  .addBox(-4.0F, -2.0F, -5.0F, 8.0F, 7.0F, 3.0F, new CubeDeformation(0.001F)),
              PartPose.offset(0.0F, 0.0F, 0.0F));
    }

    return LayerDefinition.create(mesh, beard ? 80 : 64, 64);
  }
}
