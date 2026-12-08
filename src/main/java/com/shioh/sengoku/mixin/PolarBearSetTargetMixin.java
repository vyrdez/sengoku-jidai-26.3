package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PolarBear.class)
public class PolarBearSetTargetMixin {
   private static final String ALERT_TAG_PREFIX = "sengoku_last_alert:";
   private static final long COOLDOWN_TICKS = 40L;

   @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
   private void onSetTarget(LivingEntity target, CallbackInfo ci) {
      try {
         PolarBear self = (PolarBear)(Object)this;
         if (target == null) {
            return;
         }

         if (self.level() == null) {
            return;
         }

         long now = self.level().getGameTime();
         String toRemove = null;

         for (String t : self.entityTags()) {
            if (t.startsWith("sengoku_last_alert:")) {
               try {
                  long last = Long.parseLong(t.substring("sengoku_last_alert:".length()));
                  if (now - last <= 40L && self.getTarget() == target) {
                     ci.cancel();
                     return;
                  }

                  toRemove = t;
                  break;
               } catch (NumberFormatException var13) {
               }
            }
         }

         if (toRemove != null) {
            try {
               self.entityTags().remove(toRemove);
            } catch (Throwable var12) {
            }
         }

         try {
            self.addTag("sengoku_last_alert:" + now);
         } catch (Throwable var11) {
         }
      } catch (Throwable var14) {
      }
   }
}
