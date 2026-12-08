package com.shioh.sengoku.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.entity.SarugamiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

@Environment(EnvType.CLIENT)
public class SarugamiModel extends HierarchicalModel<SarugamiEntity> implements ArmedModel<com.shioh.sengoku.client.renderer.SengokuRenderState> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "sarugami"), "main");
   private final ModelPart head;
   private final ModelPart headwear;
   private final ModelPart body;
   private final ModelPart leftArm;
   private final ModelPart rightArm;
   private final ModelPart leftLeg;
   private final ModelPart rightLeg;
   private final ModelPart tail;
   private final ModelPart leftEar;
   private final ModelPart rightEar;

   public SarugamiModel(ModelPart root) {
      super(root);
      this.head = root.getChild("head");
      this.headwear = root.getChild("headwear");
      this.body = root.getChild("body");
      this.leftArm = root.getChild("left_arm");
      this.rightArm = root.getChild("right_arm");
      this.leftLeg = root.getChild("left_leg");
      this.rightLeg = root.getChild("right_leg");
      this.tail = this.body.getChild("tail");
      this.leftEar = this.headwear.getChild("left_ear");
      this.rightEar = this.headwear.getChild("right_ear");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -4.0F, 0.0F));
      PartDefinition headwear = root.addOrReplaceChild("headwear", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 0.0F));
      headwear.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(0, 48).addBox(-7.0F, -6.0F, -1.0F, 3.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      headwear.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(0, 48).mirror().addBox(4.0F, -6.0F, -1.0F, 3.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition body = root.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(40, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 11.0F), PartPose.offset(0.0F, 7.0F, 2.5F));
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

   public void setupAnim(SarugamiEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0);
      this.headwear.yRot = this.head.yRot;
      this.headwear.xRot = this.head.xRot;
      this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
      this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
      if (entity.sengoku$isBlockingPose()) {
         SengokuTwoHandBlockPose.apply(this.rightArm, this.leftArm, entity.getMainArm());
      } else if (entity.sengoku$isWindupPose()) {
         SengokuWindupPose.apply(this.rightArm, this.leftArm, entity.getMainArm());
      } else if (entity.isAggressive()) {
         this.rightArm.xRot = -1.0F + this.rightArm.xRot * 0.5F;
         this.leftArm.xRot = -0.8F + this.leftArm.xRot * 0.5F;
      }

      float tailBase = 0.6F;
      float speed = entity.isAggressive() ? 0.25F : 0.1F;
      this.tail.xRot = tailBase + Mth.sin(ageInTicks * speed) * 0.3F;
      this.tail.yRot = Mth.cos(ageInTicks * speed * 0.7F) * 0.25F;
      float earSway = Mth.sin(ageInTicks * 0.12F) * 0.12F;
      this.leftEar.zRot = earSway;
      this.rightEar.zRot = -earSway;
   }

   

   public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
      ModelPart modelpart = this.getArm(arm);
      modelpart.translateAndRotate(poseStack);
   }

   protected ModelPart getArm(HumanoidArm arm) {
      return arm == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
   }

   @Override
   public void translateToHand(com.shioh.sengoku.client.renderer.SengokuRenderState state, net.minecraft.world.entity.HumanoidArm arm, com.mojang.blaze3d.vertex.PoseStack poseStack) {
      this.translateToHand(arm, poseStack);
   }
}
