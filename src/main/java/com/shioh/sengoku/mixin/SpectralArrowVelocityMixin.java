package com.shioh.sengoku.mixin;

import com.shioh.sengoku.config.SengokuConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpectralArrow.class)
public class SpectralArrowVelocityMixin {
   private static final double DEFLECTION_THRESHOLD = 4.0;
   private static final double REALISTIC_GUNS_MULTIPLIER = 8.0;
   private boolean wasDeflected = false;
   private boolean hasBoosted = false;

   @Inject(method = "tick", at = @At("HEAD"))
   private void increaseBulletSpeed(CallbackInfo ci) {
      SpectralArrow arrow = (SpectralArrow)(Object)this;
      AbstractArrowAccessor accessor = (AbstractArrowAccessor)arrow;
      if (!this.hasBoosted) {
         this.hasBoosted = true;
         SengokuConfig config = SengokuConfig.getInstance();
         double multiplier = config.realisticGunsMode ? 8.0 : config.spectralBulletMultiplier;
         Entity owner = arrow.getOwner();
         LivingEntity ownerTarget = null;
         if (owner instanceof Pillager pillagerOwner) {
            ownerTarget = pillagerOwner.getTarget();
         }

         if (ownerTarget != null) {
            double dx = ownerTarget.getX() - arrow.getX();
            double dy = ownerTarget.getY() + ownerTarget.getBbHeight() * 0.5 - arrow.getY();
            double dz = ownerTarget.getZ() - arrow.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist > 1.0E-4) {
               double speed = arrow.getDeltaMovement().length() * multiplier;
               arrow.setDeltaMovement(new Vec3(dx / dist * speed, dy / dist * speed, dz / dist * speed));
            }
         } else {
            arrow.setDeltaMovement(arrow.getDeltaMovement().scale(multiplier));
         }

         arrow.setNoGravity(true);
         accessor.setLife(0);
      }

      double currentSpeed = arrow.getDeltaMovement().length();
      if (arrow.tickCount > 1 && currentSpeed < 4.0 && !this.wasDeflected && !accessor.sengoku$isInGround()) {
         arrow.setNoGravity(false);
         this.wasDeflected = true;
         if (currentSpeed > 0.01) {
            arrow.setDeltaMovement(arrow.getDeltaMovement().normalize().scale(1.5));
         }
      }

      if (!accessor.sengoku$isInGround() && arrow.getDeltaMovement().lengthSqr() > 0.01 && !this.wasDeflected) {
         accessor.setLife(0);
      }

      if (!accessor.sengoku$isInGround() && arrow.getDeltaMovement().lengthSqr() < 0.001 && accessor.getLife() > 100) {
      }
   }
}
