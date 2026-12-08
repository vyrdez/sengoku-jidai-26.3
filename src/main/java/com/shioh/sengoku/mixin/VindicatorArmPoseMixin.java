package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.SengokuBlockingPoseEntity;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Vindicator.class)
public abstract class VindicatorArmPoseMixin {
   @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
   private void sengoku$blockingArmPose(CallbackInfoReturnable<IllagerArmPose> cir) {
      if (this instanceof SengokuBlockingPoseEntity blockable && blockable.sengoku$isBlockingPose()) {
         cir.setReturnValue(IllagerArmPose.ATTACKING);
      }
   }
}
