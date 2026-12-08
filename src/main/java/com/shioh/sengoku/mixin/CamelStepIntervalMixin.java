package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class CamelStepIntervalMixin {
   private static final float STEP_INTERVAL_MULTIPLIER = 3.0F;

   @Inject(method = "nextStep", at = @At("HEAD"), cancellable = true)
   private void sengoku$widenCamelStepInterval(CallbackInfoReturnable<Float> cir) {
      if ((Object)this instanceof Camel) {
         Entity self = (Entity)(Object)this;
         cir.setReturnValue((int)self.moveDist + 3.0F);
      }
   }
}
