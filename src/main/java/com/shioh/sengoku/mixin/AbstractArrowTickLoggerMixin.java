package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowTickLoggerMixin {
   @Unique
   private Vec3 sengoku_lastVel = null;

   private AbstractArrow self() {
      return (AbstractArrow)(Object)this;
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void sengoku$onTick(CallbackInfo ci) {
      try {
         AbstractArrow a = this.self();
         if (a.level().isClientSide()) {
            return;
         }

         Vec3 cur = a.getDeltaMovement();
         if (this.sengoku_lastVel != null) {
            double curLen = cur.length();
            double lastLen = this.sengoku_lastVel.length();
            if (curLen > 1.0E-6 && lastLen > 1.0E-6) {
               double dot = cur.normalize().dot(this.sengoku_lastVel.normalize());
               if (dot < -0.9) {
               }
            }
         }

         this.sengoku_lastVel = cur;
      } catch (Throwable t) {
         t.printStackTrace();
      }
   }
}
