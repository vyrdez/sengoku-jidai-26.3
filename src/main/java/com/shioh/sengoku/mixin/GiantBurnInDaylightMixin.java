package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Giant.class)
public class GiantBurnInDaylightMixin {
   @Inject(method = "tick", at = @At("HEAD"))
   private void sengoku$burnInDaylight(CallbackInfo ci) {
      Giant giant = (Giant)(Object)this;
      if (giant.level().isBrightOutside() && !giant.level().isClientSide() && giant.level().dimension() == Level.OVERWORLD && !giant.level().isClientSide()) {
         try {
            sengokuFabric.LOGGER.info("[Giant] Vanish triggered at time {} for entity {}", giant.level().getGameTime(), giant.getStringUUID());
         } catch (Throwable var10) {
         }

         for (int i = 0; i < 30; i++) {
            double px = giant.getX() + (giant.getRandom().nextDouble() - 0.5) * giant.getBbWidth();
            double py = giant.getY() + giant.getBbHeight() * 0.5;
            double pz = giant.getZ() + (giant.getRandom().nextDouble() - 0.5) * giant.getBbWidth();
            giant.level().addParticle(ParticleTypes.LARGE_SMOKE, px, py, pz, 0.0, 0.05, 0.0);
         }

         giant.discard();
      }
   }
}
