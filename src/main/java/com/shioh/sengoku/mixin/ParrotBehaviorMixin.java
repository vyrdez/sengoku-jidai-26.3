package com.shioh.sengoku.mixin;

import com.shioh.sengoku.ai.ParrotCautiousTemptGoal;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.CrowEntity;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.parrot.Parrot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Parrot.class)
public class ParrotBehaviorMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void addCautiousTemptGoal(CallbackInfo ci) {
      Parrot self = (Parrot)(Object)this;
      Mob mob = (Mob)(Object)this;
      SengokuConfig cfg = SengokuConfig.getInstance();
      if (self instanceof CrowEntity) {
         if (!cfg.crowsFleeEnabled) {
            return;
         }
      } else if (!cfg.parrotsFleeEnabled) {
         return;
      }

      for (WrappedGoal goal : ((MobAccessor)mob)
         .getGoalSelector()
         .getAvailableGoals()
         .stream()
         .filter(goalx -> goalx.getGoal() instanceof TemptGoal)
         .collect(Collectors.toSet())) {
         ((MobAccessor)mob).getGoalSelector().removeGoal(goal.getGoal());
      }

      ((MobAccessor)mob).getGoalSelector().addGoal(1, new ParrotCautiousTemptGoal(self, 3.0, 0.6));
   }
}
