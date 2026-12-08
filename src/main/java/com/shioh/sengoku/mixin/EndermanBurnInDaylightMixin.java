package com.shioh.sengoku.mixin;

import com.shioh.sengoku.system.MistWeatherSystem;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Enderman.class)
public class EndermanBurnInDaylightMixin {
   @Inject(method = "aiStep", at = @At("HEAD"))
   private void sengoku$burnInDaylight(CallbackInfo ci) {
      Enderman enderman = (Enderman)(Object)this;
      if (!MistWeatherSystem.isMisty(enderman.level())) {
         if (enderman.level().isBrightOutside() && !enderman.level().isClientSide() && enderman.level().dimension() == Level.OVERWORLD) {
            float brightness = enderman.getLightLevelDependentMagicValue();
            if (brightness > 0.5F && enderman.level().canSeeSky(enderman.blockPosition())) {
               enderman.discard();
            }
         }
      }
   }
}
