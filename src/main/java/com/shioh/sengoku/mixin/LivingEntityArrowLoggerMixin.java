package com.shioh.sengoku.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityArrowLoggerMixin {
   @Inject(method = "hurtServer", at = @At("HEAD"))
   private void sengoku$logArrowHead(net.minecraft.server.level.ServerLevel serverLevel, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (!((Object)this instanceof LivingEntity living)) {
            return;
         }

         if (living.level().isClientSide()) {
            return;
         }

         if (source.getDirectEntity() instanceof AbstractArrow a && !(a instanceof SpectralArrow)) {
         }
      } catch (Throwable var8) {
      }
   }

   @Inject(method = "hurtServer", at = @At("TAIL"))
   private void sengoku$logArrowTail(net.minecraft.server.level.ServerLevel serverLevel, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (!((Object)this instanceof LivingEntity living)) {
            return;
         }

         if (living.level().isClientSide()) {
            return;
         }

         if (source.getDirectEntity() instanceof AbstractArrow a && !(a instanceof SpectralArrow)) {
         }
      } catch (Throwable var8) {
      }
   }
}
