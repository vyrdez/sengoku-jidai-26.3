package com.shioh.sengoku.mixin;

import com.shioh.sengoku.ai.LlamaCautiousTemptGoal;
import com.shioh.sengoku.config.SengokuConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Llama.class)
public class LlamaBehaviorMixin {
   @Inject(method = "registerGoals", at = @At("RETURN"))
   private void modifyLlamaBehavior(CallbackInfo ci) {
      Llama self = (Llama)(Object)this;
      if (!(self instanceof TraderLlama)) {
         Mob mob = (Mob)(Object)this;
         if (SengokuConfig.getInstance().llamasFleeEnabled) {
            for (WrappedGoal wrappedGoal : ((MobAccessor)mob).getGoalSelector().getAvailableGoals()) {
               if (wrappedGoal.getGoal() instanceof TemptGoal) {
                  ((MobAccessor)mob).getGoalSelector().removeGoal(wrappedGoal.getGoal());
                  break;
               }
            }

            ((MobAccessor)mob).getGoalSelector().addGoal(1, new LlamaCautiousTemptGoal(self, 1.3, 0.8));
         }
      }
   }
}
