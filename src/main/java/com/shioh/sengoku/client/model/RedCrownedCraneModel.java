package com.shioh.sengoku.client.model;

import com.shioh.sengoku.entity.RedCrownedCraneEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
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
public class RedCrownedCraneModel extends HierarchicalModel<RedCrownedCraneEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "red_crowned_crane"), "main");
   private final ModelPart root;
   private final ModelPart body;
   private final ModelPart neck;
   private final ModelPart head;
   private final ModelPart right_leg;
   private final ModelPart left_leg;
   private final ModelPart left_wing;
   private final ModelPart right_wing;
   private final ModelPart[] allParts;
   private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_HEAD = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, 10.0F), new RedCrownedCraneModel.Keyframe(0.9583F, 15.0F), new RedCrownedCraneModel.Keyframe(2.25F, 10.0F)
   };
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_NECK = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, 8.0F), new RedCrownedCraneModel.Keyframe(0.9583F, 12.0F), new RedCrownedCraneModel.Keyframe(2.25F, 8.0F)
   };
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_BODY = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, 5.0F), new RedCrownedCraneModel.Keyframe(0.9583F, 2.5F), new RedCrownedCraneModel.Keyframe(2.25F, 5.0F)
   };
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_RLEG = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, 10.0F), new RedCrownedCraneModel.Keyframe(1.1667F, 18.0F), new RedCrownedCraneModel.Keyframe(2.25F, 10.0F)
   };
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_LLEG = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, 18.0F), new RedCrownedCraneModel.Keyframe(1.1667F, 10.0F), new RedCrownedCraneModel.Keyframe(2.25F, 18.0F)
   };
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_LWING = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, -10.0F), new RedCrownedCraneModel.Keyframe(0.7083F, -15.0F), new RedCrownedCraneModel.Keyframe(2.25F, -10.0F)
   };
   private static final RedCrownedCraneModel.Keyframe[] KF_IDLE_RWING = new RedCrownedCraneModel.Keyframe[]{
      new RedCrownedCraneModel.Keyframe(0.0F, 10.0F), new RedCrownedCraneModel.Keyframe(0.7083F, 15.0F), new RedCrownedCraneModel.Keyframe(2.25F, 10.0F)
   };

   public RedCrownedCraneModel(ModelPart root) {
      super(root);
      this.root = root;
      this.body = root.getChild("body");
      this.neck = root.getChild("neck");
      this.head = this.neck.getChild("head");
      this.right_leg = root.getChild("right_leg");
      this.left_leg = root.getChild("left_leg");
      this.left_wing = root.getChild("left_wing");
      this.right_wing = root.getChild("right_wing");
      this.allParts = root.getAllParts().toArray(ModelPart[]::new);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition body = root.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 6.0F, -1.0F)
      );
      PartDefinition neck = root.addOrReplaceChild(
         "neck",
         CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 3.0F, -1.5F)
      );
      PartDefinition head = neck.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 14).addBox(-1.5F, -3.0F, -4.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -16.0F, 0.0F)
      );
      PartDefinition right_leg = root.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(30, 0).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offset(-1.5F, 9.0F, 2.0F)
      );
      PartDefinition left_leg = root.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(30, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(1.5F, 9.0F, 2.0F)
      );
      PartDefinition left_wing = root.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(24, 10).addBox(0.0F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
         PartPose.offset(3.5F, 6.0F, 0.0F)
      );
      PartDefinition right_wing = root.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(24, 10).mirror().addBox(-1.0F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offset(-3.5F, 6.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 128, 128);
   }

   

   public void setupAnim(RedCrownedCraneEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      for (ModelPart part : this.allParts) {
         part.resetPose();
      }
      if (limbSwingAmount > 0.001F) {
         this.animateWalk(limbSwing, limbSwingAmount);
      } else {
         this.animateIdle(ageInTicks);
         this.neck.yRot = netHeadYaw * DEG_TO_RAD;
         this.neck.xRot += headPitch * DEG_TO_RAD * 0.7F;
         this.head.xRot += headPitch * DEG_TO_RAD * 0.3F;
      }
   }

   private void animateIdle(float ageInTicks) {
      float time = ageInTicks / 20.0F % 2.4167F;
      this.head.xRot = this.lerp(time, KF_IDLE_HEAD) * DEG_TO_RAD;
      this.neck.xRot = this.lerp(time, KF_IDLE_NECK) * DEG_TO_RAD;
      this.body.xRot = this.lerp(time, KF_IDLE_BODY) * DEG_TO_RAD;
      this.right_leg.xRot = this.lerp(time, KF_IDLE_RLEG) * DEG_TO_RAD;
      this.left_leg.xRot = this.lerp(time, KF_IDLE_LLEG) * DEG_TO_RAD;
      this.left_wing.zRot = this.lerp(time, KF_IDLE_LWING) * DEG_TO_RAD;
      this.right_wing.zRot = this.lerp(time, KF_IDLE_RWING) * DEG_TO_RAD;
   }

   private void animateWalk(float limbSwing, float limbSwingAmount) {
      float time = limbSwing * 0.5F % 1.0F;
      this.neck.xRot = limbSwingAmount * 0.1F * (float) (Math.PI / 180.0);
      this.head.xRot = limbSwingAmount * 0.08F * (float) (Math.PI / 180.0);
      float bodyBob = Mth.sin(time * (float) Math.PI) * limbSwingAmount;
      this.body.y += bodyBob * 0.5F;
      float rightLegAngle = Mth.sin(time * (float) Math.PI);
      float leftLegAngle = Mth.sin((time + 0.5F) * (float) Math.PI);
      this.right_leg.xRot = (15.0F + rightLegAngle * 30.0F) * limbSwingAmount * (float) (Math.PI / 180.0);
      this.left_leg.xRot = (15.0F + leftLegAngle * 30.0F) * limbSwingAmount * (float) (Math.PI / 180.0);
      float wingFlap = Mth.sin(time * (float) Math.PI * 2.0F);
      this.left_wing.zRot = (-10.0F + wingFlap * 5.0F) * limbSwingAmount * (float) (Math.PI / 180.0);
      this.right_wing.zRot = (10.0F - wingFlap * 5.0F) * limbSwingAmount * (float) (Math.PI / 180.0);
   }

   private float lerp(float time, RedCrownedCraneModel.Keyframe... keyframes) {
      if (keyframes.length == 0) {
         return 0.0F;
      }

      if (keyframes.length == 1) {
         return keyframes[0].value;
      }

      for (int i = 0; i < keyframes.length - 1; i++) {
         RedCrownedCraneModel.Keyframe k1 = keyframes[i];
         RedCrownedCraneModel.Keyframe k2 = keyframes[i + 1];
         if (time >= k1.time && time <= k2.time) {
            float delta = k2.time - k1.time;
            if (delta == 0.0F) {
               return k1.value;
            }

            float progress = (time - k1.time) / delta;
            return Mth.lerp(progress, k1.value, k2.value);
         }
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
