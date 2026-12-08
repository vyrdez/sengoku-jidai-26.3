package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobAmbientIntervalMixin {
   @Inject(method = "getAmbientSoundInterval", at = @At("HEAD"), cancellable = true)
   private void sengoku$limitVindicatorAmbient(CallbackInfoReturnable<Integer> cir) {
      try {
         Mob self = (Mob)(Object)this;
         if (self instanceof AbstractIllager) {
            cir.setReturnValue(200);
         }
      } catch (Throwable var3) {
      }
   }
}
