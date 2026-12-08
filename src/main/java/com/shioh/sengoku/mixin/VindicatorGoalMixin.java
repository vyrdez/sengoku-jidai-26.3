package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import net.minecraft.world.entity.monster.illager.Vindicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Vindicator.class)
public abstract class VindicatorGoalMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void sengoku$addWeaponBlockGoal(CallbackInfo ci) {
      try {
         Vindicator self = (Vindicator)(Object)this;
         ((MobAccessor)self).getGoalSelector().addGoal(1, new WeaponBlockGoal(self));
         ((MobAccessor)self).getGoalSelector().addGoal(2, new AdvancedMeleeAttackGoal(self, 1.0, false));
      } catch (Throwable var3) {
      }
   }
}
