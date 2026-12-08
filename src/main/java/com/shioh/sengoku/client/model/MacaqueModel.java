package com.shioh.sengoku.client.model;

import com.shioh.sengoku.entity.MacaqueEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class MacaqueModel extends HierarchicalModel<MacaqueEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "macaque"), "main");
   private final ModelPart root;
   private final ModelPart body;
   private final ModelPart head;
   private final ModelPart legs;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart arms;
   private final ModelPart rightArm;
   private final ModelPart leftArm;
   private final ModelPart[] allParts;
   private final float baseBodyY;
   private final float baseBodyZ;
   private final float baseHeadY;
   private final float baseHeadZ;
   private final float baseArmsY;
   private final float baseArmsZ;
   private final float baseLegsY;
   private final float baseLegsZ;
   private final float baseRightLegZ;
   private final float baseLeftLegZ;
   private final float baseRightArmZ;
   private final float baseLeftArmZ;
   private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

   public MacaqueModel(ModelPart root) {
      super(root);
      this.root = root;
      this.body = root.getChild("body");
      this.head = this.body.getChild("head");
      this.legs = root.getChild("legs");
      this.rightLeg = this.legs.getChild("right_leg");
      this.leftLeg = this.legs.getChild("left_leg");
      this.arms = root.getChild("arms");
      this.rightArm = this.arms.getChild("right_arm");
      this.leftArm = this.arms.getChild("left_arm");
      this.allParts = root.getAllParts().toArray(ModelPart[]::new);
      this.baseBodyY = this.body.y;
      this.baseBodyZ = this.body.z;
      this.baseHeadY = this.head.y;
      this.baseHeadZ = this.head.z;
      this.baseArmsY = this.arms.y;
      this.baseArmsZ = this.arms.z;
      this.baseLegsY = this.legs.y;
      this.baseLegsZ = this.legs.z;
      this.baseRightLegZ = this.rightLeg.z;
      this.baseLeftLegZ = this.leftLeg.z;
      this.baseRightArmZ = this.rightArm.z;
      this.baseLeftArmZ = this.leftArm.z;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition modelData = new MeshDefinition();
      PartDefinition root = modelData.getRoot();
      PartDefinition body = root.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 19)
            .addBox(-4.0F, -2.3542F, -5.7292F, 8.0F, 7.0F, 10.0F)
            .texOffs(0, 0)
            .addBox(-4.5F, -2.8542F, -6.2292F, 9.0F, 8.0F, 11.0F)
            .texOffs(52, 14)
            .addBox(-1.0F, -2.3542F, 4.2708F, 2.0F, 2.0F, 3.0F),
         PartPose.offset(0.0F, 14.3542F, 1.7292F)
      );
      PartDefinition head = body.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(36, 19)
            .addBox(-3.0F, -3.4167F, -6.4167F, 6.0F, 6.0F, 6.0F)
            .texOffs(0, 36)
            .addBox(-3.5F, -3.9167F, -5.9167F, 7.0F, 7.0F, 7.0F)
            .texOffs(40, 14)
            .addBox(-2.0F, -0.6667F, -7.1667F, 4.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, -0.9375F, -4.3125F)
      );
      PartDefinition legs = root.addOrReplaceChild("legs", CubeListBuilder.create(), PartPose.offset(0.0F, 14.5F, 3.5F));
      PartDefinition right_leg = legs.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(44, 31).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 10.0F, 3.0F).texOffs(28, 36).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 10.0F, 4.0F),
         PartPose.offset(-3.75F, 0.0F, 0.25F)
      );
      PartDefinition left_leg = legs.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create()
            .texOffs(44, 31)
            .mirror()
            .addBox(-1.5F, -0.5F, -1.5F, 3.0F, 10.0F, 3.0F)
            .texOffs(28, 36)
            .mirror()
            .addBox(-2.0F, -1.5F, -2.0F, 4.0F, 10.0F, 4.0F),
         PartPose.offset(3.75F, 0.0F, 0.25F)
      );
      PartDefinition arms = root.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.offset(0.0F, 14.25F, -4.0F));
      PartDefinition right_arm = arms.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create()
            .texOffs(24, 50)
            .addBox(-1.0F, -1.25F, -1.0F, 2.0F, 11.0F, 2.0F)
            .texOffs(44, 44)
            .addBox(-1.5F, -1.25F, -1.5F, 3.0F, 10.0F, 3.0F),
         PartPose.offset(-4.0F, 0.0F, -1.0F)
      );
      PartDefinition left_arm = arms.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create()
            .mirror()
            .texOffs(24, 50)
            .addBox(-1.0F, -1.25F, -1.0F, 2.0F, 11.0F, 2.0F)
            .texOffs(44, 44)
            .addBox(-1.5F, -1.25F, -1.5F, 3.0F, 10.0F, 3.0F),
         PartPose.offset(4.0F, 0.0F, -1.0F)
      );
      return LayerDefinition.create(modelData, 64, 64);
   }

   

   private static final MacaqueModel.Keyframe[] KF_GROOM_BODY_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -55.0F), new MacaqueModel.Keyframe(0.4583F, -50.0F), new MacaqueModel.Keyframe(1.375F, -50.0F), new MacaqueModel.Keyframe(1.75F, -55.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_Y_BOB = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -1.0F), new MacaqueModel.Keyframe(0.4167F, -2.0F), new MacaqueModel.Keyframe(1.4583F, -2.0F), new MacaqueModel.Keyframe(1.75F, -1.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_HEAD_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 77.5F), new MacaqueModel.Keyframe(0.5417F, 70.0F), new MacaqueModel.Keyframe(0.625F, 80.0F),
      new MacaqueModel.Keyframe(0.7083F, 75.0F), new MacaqueModel.Keyframe(0.7917F, 80.0F), new MacaqueModel.Keyframe(0.875F, 75.0F),
      new MacaqueModel.Keyframe(0.9583F, 80.0F), new MacaqueModel.Keyframe(1.0417F, 75.0F), new MacaqueModel.Keyframe(1.125F, 80.0F),
      new MacaqueModel.Keyframe(1.2083F, 75.0F), new MacaqueModel.Keyframe(1.2917F, 80.0F), new MacaqueModel.Keyframe(1.375F, 75.0F),
      new MacaqueModel.Keyframe(1.75F, 77.5F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_ARMS_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -25.0F), new MacaqueModel.Keyframe(0.4583F, -30.0F), new MacaqueModel.Keyframe(1.0F, -28.0F),
      new MacaqueModel.Keyframe(1.5F, -30.0F), new MacaqueModel.Keyframe(1.75F, -25.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_ARMS_Z = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.4583F, 2.0F), new MacaqueModel.Keyframe(0.7083F, 0.0F),
      new MacaqueModel.Keyframe(1.5F, 2.0F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_RARM_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.4583F, -38.669F), new MacaqueModel.Keyframe(1.0F, -37.8566F),
      new MacaqueModel.Keyframe(1.5F, -38.669F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_RARM_ZROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.4583F, -11.1448F), new MacaqueModel.Keyframe(1.0F, 2.6371F),
      new MacaqueModel.Keyframe(1.5F, -11.1448F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_LARM_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.4583F, -45.0014F), new MacaqueModel.Keyframe(1.0F, -43.5368F),
      new MacaqueModel.Keyframe(1.5F, -45.0014F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_GROOM_LARM_ZROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.4583F, 13.1248F), new MacaqueModel.Keyframe(1.0F, -1.2688F),
      new MacaqueModel.Keyframe(1.5F, 13.1248F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_SIT_BODY_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -55.0F), new MacaqueModel.Keyframe(0.8333F, -47.5F), new MacaqueModel.Keyframe(1.75F, -55.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_SIT_HEAD_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 50.0F), new MacaqueModel.Keyframe(0.8333F, 45.0F), new MacaqueModel.Keyframe(1.75F, 50.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_SIT_RARM_ZROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.8333F, -10.0F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_SIT_LARM_ZROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.8333F, 10.0F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_IDLE_BODY_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -20.0F), new MacaqueModel.Keyframe(0.9167F, -15.0F), new MacaqueModel.Keyframe(1.75F, -20.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_IDLE_HEAD_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 22.5F), new MacaqueModel.Keyframe(0.9167F, 17.5F), new MacaqueModel.Keyframe(1.75F, 22.5F)
   };
   private static final MacaqueModel.Keyframe[] KF_IDLE_RARM_ZROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.9167F, -10.0F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_IDLE_LARM_ZROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.9167F, 10.0F), new MacaqueModel.Keyframe(1.75F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_WALK_BODY_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -20.0F), new MacaqueModel.Keyframe(0.5F, -17.2573F), new MacaqueModel.Keyframe(0.9167F, -15.0F),
      new MacaqueModel.Keyframe(1.2083F, -17.2713F), new MacaqueModel.Keyframe(1.5F, -20.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_WALK_BODY_Y = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.6667F, 1.83F), new MacaqueModel.Keyframe(1.5F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_WALK_HEAD_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 22.5F), new MacaqueModel.Keyframe(0.9167F, 17.5F), new MacaqueModel.Keyframe(1.5F, 22.5F)
   };
   private static final MacaqueModel.Keyframe[] KF_RUN_BODY_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, -20.0F), new MacaqueModel.Keyframe(0.125F, -17.2573F), new MacaqueModel.Keyframe(0.2083F, -15.0F),
      new MacaqueModel.Keyframe(0.25F, -17.2713F), new MacaqueModel.Keyframe(0.4167F, -20.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_RUN_BODY_Y = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 0.0F), new MacaqueModel.Keyframe(0.125F, 1.64F), new MacaqueModel.Keyframe(0.25F, 0.4F), new MacaqueModel.Keyframe(0.4167F, 0.0F)
   };
   private static final MacaqueModel.Keyframe[] KF_RUN_HEAD_XROT = new MacaqueModel.Keyframe[]{
      new MacaqueModel.Keyframe(0.0F, 22.5F), new MacaqueModel.Keyframe(0.125F, 17.5F), new MacaqueModel.Keyframe(0.4167F, 22.5F)
   };

   public void setupAnim(MacaqueEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      for (ModelPart part : this.allParts) {
         part.resetPose();
      }
      this.head.yRot = netHeadYaw * DEG_TO_RAD;
      this.head.xRot = headPitch * DEG_TO_RAD;
      if (entity.isGrooming()) {
         this.animateGroom(ageInTicks);
      } else {
         float moveSpeed = Math.abs(limbSwingAmount);
         if (moveSpeed >= 0.01F) {
            if (moveSpeed < 0.6F) {
               this.animateWalk(limbSwing, limbSwingAmount, ageInTicks);
            } else {
               this.animateRun(limbSwing, limbSwingAmount, ageInTicks);
            }
         } else {
            if (!entity.isSitting() && !entity.isBeingGroomed() && !entity.isPackSitting()) {
               this.animateIdle(ageInTicks);
            } else {
               this.animateSitting(ageInTicks);
            }
         }
      }
   }

   private void animateGroom(float ageInTicks) {
      float time = ageInTicks / 20.0F % 1.75F;
      this.body.xRot = this.lerp(time, KF_GROOM_BODY_XROT) * DEG_TO_RAD;
      float yBob = this.lerp(time, KF_GROOM_Y_BOB) * 0.12F;
      this.body.y = this.baseBodyY + yBob + 1.8F;
      this.legs.xRot = (float) (-Math.PI / 2);
      this.legs.y = this.baseLegsY + 6.75F;
      this.head.xRot = this.lerp(time, KF_GROOM_HEAD_XROT) * DEG_TO_RAD - (float) (Math.PI / 15);
      this.head.y = this.baseHeadY + yBob + 0.5F;
      this.head.z = this.baseHeadZ - 0.24F;
      this.arms.xRot = this.lerp(time, KF_GROOM_ARMS_XROT) * DEG_TO_RAD;
      this.arms.y = this.baseArmsY - 0.12F;
      this.arms.z = this.baseArmsZ + this.lerp(time, KF_GROOM_ARMS_Z) * 0.12F;
      this.rightArm.xRot = this.lerp(time, KF_GROOM_RARM_XROT) * DEG_TO_RAD;
      this.rightArm.zRot = this.lerp(time, KF_GROOM_RARM_ZROT) * DEG_TO_RAD;
      this.leftArm.xRot = this.lerp(time, KF_GROOM_LARM_XROT) * DEG_TO_RAD;
      this.leftArm.zRot = this.lerp(time, KF_GROOM_LARM_ZROT) * DEG_TO_RAD;
      this.rightLeg.zRot = -0.21816616F;
      this.leftLeg.zRot = (float) (Math.PI / 18);
   }

   private void animateSitting(float ageInTicks) {
      float time = ageInTicks / 20.0F % 1.75F;
      this.body.xRot = this.lerp(time, KF_SIT_BODY_XROT) * DEG_TO_RAD;
      this.body.y = this.baseBodyY - 0.36F + 1.8F;
      this.body.z = this.baseBodyZ + 0.12F;
      this.legs.xRot = (float) (-Math.PI / 2);
      this.legs.y = this.baseLegsY + 6.75F;
      this.head.xRot = this.lerp(time, KF_SIT_HEAD_XROT) * DEG_TO_RAD;
      this.head.y = this.baseHeadY - 0.12F;
      this.head.z = this.baseHeadZ - 0.24F;
      this.arms.xRot = -0.43633232F;
      this.arms.y = this.baseArmsY + -0.12F;
      this.arms.z = this.baseArmsZ + 0.35999998F;
      this.rightLeg.zRot = -0.21816616F;
      this.rightArm.zRot = this.lerp(time, KF_SIT_RARM_ZROT) * DEG_TO_RAD;
      this.leftArm.zRot = this.lerp(time, KF_SIT_LARM_ZROT) * DEG_TO_RAD;
      this.leftLeg.zRot = (float) (Math.PI / 18);
   }

   private void animateIdle(float ageInTicks) {
      float time = ageInTicks / 20.0F % 1.75F;
      this.body.xRot = this.lerp(time, KF_IDLE_BODY_XROT) * DEG_TO_RAD;
      this.head.xRot = this.lerp(time, KF_IDLE_HEAD_XROT) * DEG_TO_RAD;
      this.rightArm.zRot = this.lerp(time, KF_IDLE_RARM_ZROT) * DEG_TO_RAD;
      this.leftArm.zRot = this.lerp(time, KF_IDLE_LARM_ZROT) * DEG_TO_RAD;
   }

   private void animateWalk(float limbSwing, float limbSwingAmount, float ageInTicks) {
      float time = ageInTicks / 20.0F % 1.5F;
      this.body.xRot = this.lerp(time, KF_WALK_BODY_XROT) * DEG_TO_RAD;
      this.body.y = this.baseBodyY + this.lerp(time, KF_WALK_BODY_Y) * 0.1F;
      this.head.xRot = this.lerp(time, KF_WALK_HEAD_XROT) * DEG_TO_RAD;
      float swing = limbSwing;
      float amount = Math.min(1.0F, limbSwingAmount);
      this.rightLeg.xRot = Mth.cos(swing * 0.6662F) * 1.4F * amount * DEG_TO_RAD * 30.0F;
      this.leftLeg.xRot = Mth.cos(swing * 0.6662F + (float) Math.PI) * 1.4F * amount * DEG_TO_RAD * 30.0F;
      this.rightArm.xRot = Mth.cos(swing * 0.6662F + (float) Math.PI) * 1.4F * amount * DEG_TO_RAD * 30.0F;
      this.leftArm.xRot = Mth.cos(swing * 0.6662F) * 1.4F * amount * DEG_TO_RAD * 30.0F;
   }

   private void animateRun(float limbSwing, float limbSwingAmount, float ageInTicks) {
      float time = ageInTicks / 20.0F % 0.4167F;
      this.body.xRot = this.lerp(time, KF_RUN_BODY_XROT) * DEG_TO_RAD;
      this.body.y = this.baseBodyY + this.lerp(time, KF_RUN_BODY_Y) * 0.12F;
      this.head.xRot = this.lerp(time, KF_RUN_HEAD_XROT) * DEG_TO_RAD;
      float swing = limbSwing * 1.5F;
      float amount = Math.min(1.0F, limbSwingAmount);
      this.rightLeg.xRot = Mth.cos(swing * 0.6662F) * 1.6F * amount * DEG_TO_RAD * 40.0F;
      this.leftLeg.xRot = Mth.cos(swing * 0.6662F + (float) Math.PI) * 1.6F * amount * DEG_TO_RAD * 40.0F;
      this.rightArm.xRot = Mth.cos(swing * 0.6662F + (float) Math.PI) * 1.6F * amount * DEG_TO_RAD * 30.0F;
      this.leftArm.xRot = Mth.cos(swing * 0.6662F) * 1.6F * amount * DEG_TO_RAD * 30.0F;
   }

   private float lerp(float time, MacaqueModel.Keyframe... keyframes) {
      if (keyframes.length == 0) {
         return 0.0F;
      }

      if (keyframes.length == 1) {
         return keyframes[0].value;
      }

      MacaqueModel.Keyframe a = keyframes[0];

      for (int i = 1; i < keyframes.length; i++) {
         MacaqueModel.Keyframe b = keyframes[i];
         if (time <= b.time) {
            float t = (time - a.time) / Math.max(1.0E-6F, b.time - a.time);
            return a.value + (b.value - a.value) * t;
         }

         a = b;
      }

      return keyframes[keyframes.length - 1].value;
   }

   @Environment(EnvType.CLIENT)
   private static class Keyframe {
      final float time;
      final float value;

      Keyframe(float time, float value) {
         this.time = time;
         this.value = value;
      }
   }
}
