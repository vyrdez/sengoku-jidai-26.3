package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.MacaqueEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Wolf.class)
public class WolfMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void addMacaqueTargetGoal(CallbackInfo ci) {
      Wolf self = (Wolf)(Object)this;
      ((MobAccessor)self).getTargetSelector().addGoal(7, new NearestAttackableTargetGoal(self, MacaqueEntity.class, 10, true, false, (entity, serverLevel) -> !self.isTame()));
   }
}
