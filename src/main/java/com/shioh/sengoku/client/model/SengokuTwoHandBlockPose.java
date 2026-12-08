package com.shioh.sengoku.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;

@Environment(EnvType.CLIENT)
public final class SengokuTwoHandBlockPose {
   private static final float ARM_X_ROT = -1.6F;
   private static final float INWARD_Y_ROT = 0.28F;

   private SengokuTwoHandBlockPose() {
   }

   public static void apply(ModelPart rightArm, ModelPart leftArm, HumanoidArm mainArm) {
      rightArm.xRot = -1.6F;
      leftArm.xRot = -1.6F;
      rightArm.zRot = 0.0F;
      leftArm.zRot = 0.0F;
      if (mainArm == HumanoidArm.RIGHT) {
         rightArm.yRot = -0.28F;
         leftArm.yRot = 0.28F;
      } else {
         rightArm.yRot = 0.28F;
         leftArm.yRot = -0.28F;
      }
   }
}
