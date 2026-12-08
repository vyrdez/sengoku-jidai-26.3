package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityCobwebMixin {
   @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
   private void preventIllusionerCobwebSlow(BlockState state, Vec3 multiplier, CallbackInfo ci) {
      if ((Object)this instanceof Illusioner) {
         ci.cancel();
      }
   }
}
