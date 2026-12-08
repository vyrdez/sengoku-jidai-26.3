package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(SpectralArrow.class)
public class SpectralArrowSmokeMixin {
   @Unique
   private int sengoku$smokeTickDelay = 0;

   @Inject(method = "tick", at = @At("HEAD"))
   private void addSmokeTrail(CallbackInfo ci) {
      SpectralArrow arrow = (SpectralArrow)(Object)this;
      Level level = arrow.level();
      if (this.sengoku$smokeTickDelay < 1) {
         this.sengoku$smokeTickDelay++;
      } else {
         if (this.sengoku$smokeTickDelay == 1 && level.isClientSide()) {
            double speed = arrow.getDeltaMovement().length();
            if (speed > 0.5) {
               this.sengoku$smokeTickDelay = 2;

               for (int i = 0; i < 3; i++) {
                  level.addParticle(
                     ParticleTypes.SMOKE,
                     arrow.getX() + (level.random.nextDouble() - 0.5) * 0.1,
                     arrow.getY() + (level.random.nextDouble() - 0.5) * 0.1,
                     arrow.getZ() + (level.random.nextDouble() - 0.5) * 0.1,
                     0.0,
                     0.01,
                     0.0
                  );
               }
            }
         }
      }
   }
}
