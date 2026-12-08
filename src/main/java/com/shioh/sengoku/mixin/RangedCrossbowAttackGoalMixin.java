package com.shioh.sengoku.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.Pillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RangedCrossbowAttackGoal.class)
public abstract class RangedCrossbowAttackGoalMixin {
   private static final float SENGOKU_PILLAGER_ATTACK_RADIUS = 24.0F;
   private static final float BODY_TURN_SPEED = 12.0F;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void sengoku$widenPillagerRange(CallbackInfo ci) {
      RangedCrossbowAttackGoalAccessor self = (RangedCrossbowAttackGoalAccessor)this;
      Monster mobObj = self.sengoku$getMob();
      if (mobObj instanceof Pillager) {
         float radius = 24.0F;
         self.sengoku$setAttackRadiusSqr(radius * radius);
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void sengoku$forceFaceTarget(CallbackInfo ci) {
      RangedCrossbowAttackGoalAccessor self = (RangedCrossbowAttackGoalAccessor)this;
      Monster mobObj = self.sengoku$getMob();
      if (mobObj instanceof Pillager) {
         LivingEntity target = mobObj.getTarget();
         if (target != null) {
            double dx = target.getX() - mobObj.getX();
            double dz = target.getZ() - mobObj.getZ();
            float desiredYaw = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float currentYaw = mobObj.getYRot();
            float delta = Mth.wrapDegrees(desiredYaw - currentYaw);
            float clampedDelta = Mth.clamp(delta, -12.0F, 12.0F);
            float newYaw = currentYaw + clampedDelta;
            mobObj.setYRot(newYaw);
            mobObj.yBodyRot = newYaw;
            mobObj.yHeadRot = newYaw;
         }
      }
   }
}
