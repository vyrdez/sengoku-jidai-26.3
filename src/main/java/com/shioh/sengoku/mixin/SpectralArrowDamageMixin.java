package com.shioh.sengoku.mixin;

import com.shioh.sengoku.config.SengokuConfig;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AbstractArrow.class)
public abstract class SpectralArrowDamageMixin {
   @ModifyVariable(method = "onHitEntity", at = @At("STORE"), ordinal = 0)
   private double sengoku$scaleSpectralDamage(double d) {
      if (!((Object)this instanceof SpectralArrow)) {
         return d;
      }

      SengokuConfig config = SengokuConfig.getInstance();
      return d * config.spectralBulletDamageMultiplier;
   }
}
