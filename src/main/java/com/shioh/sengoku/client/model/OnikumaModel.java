package com.shioh.sengoku.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.entity.OnikumaEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class OnikumaModel extends HierarchicalModel<OnikumaEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "onikuma"), "main");
   private final ModelPart head;
   private final ModelPart headwear;
   private final ModelPart body;
   private final ModelPart loinclothFront;
   private final ModelPart loinclothBack;
   private final ModelPart leftArm;
   private final ModelPart rightArm;
   private final ModelPart leftLeg;
   private final ModelPart rightLeg;
   private final ModelPart leftEar;
   private final ModelPart rightEar;
   private final ModelPart horns;

   public OnikumaModel(ModelPart root) {
      super(root);
      this.head = root.getChild("head");
      this.headwear = root.getChild("headwear");
      this.body = root.getChild("body");
      this.leftArm = root.getChild("left_arm");
      this.rightArm = root.getChild("right_arm");
      this.leftLeg = root.getChild("left_leg");
      this.rightLeg = root.getChild("right_leg");
      this.loinclothFront = this.body.getChild("loincloth_front");
      this.loinclothBack = this.body.getChild("loincloth_back");
      this.leftEar = this.headwear.getChild("left_ear");
      this.rightEar = this.headwear.getChild("right_ear");
      this.horns = this.headwear.getChild("horns");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition head = root.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -4.0F, 0.0F)
      );
      PartDefinition headwear = root.addOrReplaceChild(
         "headwear",
         CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)),
         PartPose.offset(0.0F, -4.0F, 0.0F)
      );
      PartDefinition horns = headwear.addOrReplaceChild(
         "horns", CubeListBuilder.create().texOffs(0, 38).addBox(-5.0F, -10.0F, -1.0F, 10.0F, 6.0F, 0.0F), PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      headwear.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(40, 38).addBox(-7.0F, -6.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      headwear.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(40, 38).mirror().addBox(4.0F, -6.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition body = root.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(16, 16)
            .addBox(-4.0F, -4.0F, -2.0F, 8.0F, 12.0F, 4.0F)
            .texOffs(16, 32)
            .addBox(-4.5F, -5.0F, -2.5F, 9.0F, 13.0F, 5.0F, new CubeDeformation(0.25F)),
         PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      body.addOrReplaceChild(
         "loincloth_front", CubeListBuilder.create().texOffs(0, 48).addBox(-4.5F, -8.0F, -0.1F, 9.0F, 10.0F, 0.0F), PartPose.offset(0.0F, 9.5F, -2.3F)
      );
      body.addOrReplaceChild(
         "loincloth_back", CubeListBuilder.create().texOffs(18, 48).addBox(-4.5F, -8.0F, 0.1F, 9.0F, 10.0F, 0.0F), PartPose.offset(0.0F, 9.5F, 2.3F)
      );
      root.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, -2.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(48, 16).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, -2.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 8.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 8.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void setupAnim(OnikumaEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0);
      this.headwear.yRot = this.head.yRot;
      this.headwear.xRot = this.head.xRot;
      this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
      this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
      float sway = Mth.sin(ageInTicks * 0.1F) * 0.15F;
      this.leftEar.zRot = sway;
      this.rightEar.zRot = -sway;
      this.horns.xRot = 0.2F + Mth.sin(ageInTicks * 0.05F) * 0.05F;
   }

   
}
