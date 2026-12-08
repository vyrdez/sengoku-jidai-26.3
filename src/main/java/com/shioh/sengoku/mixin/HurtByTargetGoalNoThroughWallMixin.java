package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HurtByTargetGoal.class)
public abstract class HurtByTargetGoalNoThroughWallMixin {
   @Inject(method = "alertOthers", at = @At("HEAD"), cancellable = true)
   private void onAlertOthers(LivingEntity attacker, CallbackInfo ci) {
      HurtByTargetGoalAccessor accessor = (HurtByTargetGoalAccessor)this;
      Mob mob = accessor.getMob();
      if (mob != null && attacker != null) {
         try {
            if (mob instanceof AbstractIllager && attacker instanceof Player && !mob.hasLineOfSight(attacker)) {
               ci.cancel();
            }
         } catch (Throwable var6) {
         }
      }
   }

   @Inject(method = "alertOthers", at = @At("HEAD"), cancellable = true)
   private void onAlertOthersFallback(CallbackInfo ci) {
      HurtByTargetGoalAccessor accessor = (HurtByTargetGoalAccessor)this;
      Mob mob = accessor.getMob();
      if (mob != null) {
         LivingEntity attacker = mob.getLastHurtByMob();
         if (attacker != null) {
            try {
               if (mob instanceof AbstractIllager && attacker instanceof Player && !mob.hasLineOfSight(attacker)) {
                  ci.cancel();
               }
            } catch (Throwable var6) {
            }
         }
      }
   }
}
