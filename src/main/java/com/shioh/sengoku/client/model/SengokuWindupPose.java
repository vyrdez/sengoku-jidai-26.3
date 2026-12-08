package com.shioh.sengoku.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;

@Environment(EnvType.CLIENT)
public final class SengokuWindupPose {
   private static final float MAIN_ARM_X_ROT = -2.4F;
   private static final float OFF_ARM_X_ROT = -0.6F;
   private static final float MAIN_ARM_Z_ROT = 1.55F;

   private SengokuWindupPose() {
   }

   public static void apply(ModelPart rightArm, ModelPart leftArm, HumanoidArm mainArm) {
      ModelPart main = mainArm == HumanoidArm.RIGHT ? rightArm : leftArm;
      ModelPart off = mainArm == HumanoidArm.RIGHT ? leftArm : rightArm;
      main.xRot = -2.4F;
      main.yRot = 0.0F;
      main.zRot = mainArm == HumanoidArm.RIGHT ? -1.55F : 1.55F;
      off.xRot = -0.6F;
      off.yRot = 0.0F;
      off.zRot = 0.0F;
   }
}
