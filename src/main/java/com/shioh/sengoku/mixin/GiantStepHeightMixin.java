package com.shioh.sengoku.mixin;

import java.lang.reflect.Field;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Giant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Giant.class)
public abstract class GiantStepHeightMixin {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void setHighStepHeight(CallbackInfo ci) {
      var attr = ((net.minecraft.world.entity.LivingEntity)(Object)this).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
      if (attr != null) {
         attr.setBaseValue(3.0);
      }
   }
}
