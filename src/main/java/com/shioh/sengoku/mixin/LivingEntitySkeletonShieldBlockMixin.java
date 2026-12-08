package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ai.SkeletonShieldBlockGoal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntitySkeletonShieldBlockMixin {
   private static final int SKELETON_SHIELD_POSTURE_DAMAGE = 4;

   @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
   private void sengoku$skeletonShieldBlock(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      LivingEntity self = (LivingEntity)(Object)this;
      if (self instanceof AbstractSkeleton skeleton) {
         if (SkeletonShieldBlockGoal.isCurrentlyBlocking(skeleton)) {
            Entity attackerE = source.getEntity();
            LivingEntity attacker = attackerE instanceof LivingEntity ? (LivingEntity)attackerE : null;

            try {
               SkeletonShieldBlockGoal.onSuccessfulShieldBlock(skeleton, attacker, 4);
            } catch (Throwable var9) {
            }

            cir.setReturnValue(false);
         }
      }
   }
}
