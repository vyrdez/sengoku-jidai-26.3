package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpectralArrow.class)
public abstract class SpectralArrowNoGlowMixin {
   @Inject(method = "doPostHurtEffects", at = @At("HEAD"), cancellable = true)
   private void removeGlowingEffect(LivingEntity living, CallbackInfo ci) {
      ci.cancel();
   }
}
