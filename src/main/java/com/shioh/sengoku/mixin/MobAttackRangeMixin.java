package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobAttackRangeMixin {
   private static final double SENGOKU_SPIDER_EXTRA_REACH = 0.5;

   @Inject(method = "getAttackBoundingBox", at = @At("RETURN"), cancellable = true)
   private void sengoku$widenSpiderAttackRange(double reach, CallbackInfoReturnable<AABB> cir) {
      if ((Object)this instanceof Spider) {
         cir.setReturnValue(((AABB)cir.getReturnValue()).inflate(0.5, 0.0, 0.5));
      }
   }
}
