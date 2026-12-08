package com.shioh.sengoku.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.entity.SengokuBlockingPoseEntity;
import com.shioh.sengoku.entity.SengokuWindupPoseEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ArmedModel;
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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;

@Environment(EnvType.CLIENT)
public class WarlordModel extends HierarchicalModel<WarlordEntity> implements ArmedModel<com.shioh.sengoku.client.renderer.SengokuRenderState> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "warlord"), "main");
   private final ModelPart head;
   private final ModelPart body;
   private final ModelPart leftArm;
   private final ModelPart rightArm;
   private final ModelPart leftLeg;
   private final ModelPart rightLeg;

   public WarlordModel(ModelPart root) {
      super(root);
      this.head = root.getChild("head");
      this.body = root.getChild("body");
      this.leftArm = root.getChild("left_arm");
      this.rightArm = root.getChild("right_arm");
      this.leftLeg = root.getChild("left_leg");
      this.rightLeg = root.getChild("right_leg");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -4.0F, 0.0F));
      PartDefinition body = root.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(16, 16)
            .addBox(-4.0F, -4.0F, -2.0F, 8.0F, 12.0F, 4.0F)
            .texOffs(16, 32)
            .addBox(-4.5F, -4.5F, -2.5F, 9.0F, 13.0F, 5.0F, new CubeDeformation(0.2F)),
         PartPose.offset(0.0F, -2.0F, 0.0F)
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

   public void setupAnim(WarlordEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0);
      if (entity instanceof SengokuBlockingPoseEntity blockable && blockable.sengoku$isBlockingPose()) {
         SengokuTwoHandBlockPose.apply(this.rightArm, this.leftArm, entity.getMainArm());
      } else if (entity instanceof SengokuWindupPoseEntity windup && windup.sengoku$isWindupPose()) {
         SengokuWindupPose.apply(this.rightArm, this.leftArm, entity.getMainArm());
      } else {
         this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
         this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
         this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
         this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
         if (entity.isAggressive()) {
            this.rightArm.xRot = -1.2F + this.rightArm.xRot * 0.5F;
            this.leftArm.xRot = -1.0F + this.leftArm.xRot * 0.5F;
         }

         try {
            IllagerArmPose pose = entity.getArmPose();
            if (pose == IllagerArmPose.BOW_AND_ARROW && entity.isUsingItem() && entity.hasRangedWeapon()) {
               float aimX = -1.2F;
               float inward = 0.28F;
               boolean mainIsRight = entity.getMainArm() == HumanoidArm.RIGHT;
               this.rightArm.xRot = aimX;
               this.leftArm.xRot = aimX;
               if (mainIsRight) {
                  this.rightArm.yRot = -inward;
                  this.leftArm.yRot = inward;
               } else {
                  this.rightArm.yRot = inward;
                  this.leftArm.yRot = -inward;
               }
            }
         } catch (Throwable var11) {
         }
      }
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
