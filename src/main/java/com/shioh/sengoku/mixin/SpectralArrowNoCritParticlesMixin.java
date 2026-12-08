package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpectralArrow.class)
public abstract class SpectralArrowNoCritParticlesMixin {
   @Inject(method = "tick", at = @At("HEAD"))
   private void disableCritParticles(CallbackInfo ci) {
      SpectralArrow arrow = (SpectralArrow)(Object)this;
      if (arrow.isCritArrow()) {
         arrow.setCritArrow(false);
      }
   }
}
