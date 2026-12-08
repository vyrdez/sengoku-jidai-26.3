package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public class PillagerArrowVelocityMixin {
   private static final double DEFLECTION_THRESHOLD = 4.0;
   private boolean wasDeflected = false;

   @Inject(method = "tick", at = @At("HEAD"))
   private void increaseBulletSpeed(CallbackInfo ci) {
      AbstractArrow arrow = (AbstractArrow)(Object)this;
      if (!(arrow instanceof SpectralArrow)) {
         Entity owner = arrow.getOwner();
         if (owner instanceof Pillager) {
            AbstractArrowAccessor accessor = (AbstractArrowAccessor)arrow;
            if (arrow.tickCount == 0) {
               arrow.setDeltaMovement(arrow.getDeltaMovement().scale(8.0));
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
   }
}
