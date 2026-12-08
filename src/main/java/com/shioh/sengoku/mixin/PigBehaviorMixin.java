package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.ai.DefendAlliesTargetGoal;
import com.shioh.sengoku.ai.PigMeleeAttackGoal;
import com.shioh.sengoku.config.SengokuConfig;
import java.util.Iterator;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.pig.Pig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Pig.class)
public class PigBehaviorMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void sengoku$addBoarLikeGoals(CallbackInfo ci) {
      Pig self = (Pig)(Object)this;
      Mob mob = (Mob)(Object)this;

      try {
         SengokuConfig cfg = SengokuConfig.getInstance();
         boolean enabled = cfg == null || cfg.pigBoarBehaviorEnabled;
         if (enabled) {
            Iterator<WrappedGoal> goalIterator = ((MobAccessor)mob).getGoalSelector().getAvailableGoals().iterator();

            while (goalIterator.hasNext()) {
               WrappedGoal wrappedGoal = goalIterator.next();
               if (wrappedGoal.getGoal() instanceof PanicGoal) {
                  goalIterator.remove();
                  ((MobAccessor)mob).getGoalSelector().removeGoal(wrappedGoal.getGoal());
               }
            }

            ((MobAccessor)mob).getTargetSelector().addGoal(1, new HurtByTargetGoal((PathfinderMob)mob, new Class[0]).setAlertOthers(new Class[0]));
            ((MobAccessor)mob).getTargetSelector().addGoal(2, new DefendAlliesTargetGoal<Mob>(mob, cfg != null ? cfg.pigCallForHelpRadius : 12.0));

            try {
               ((MobAccessor)mob).getGoalSelector().addGoal(3, new PigMeleeAttackGoal((PathfinderMob)mob, 1.2, false));
            } catch (Throwable t2) {
               sengokuFabric.LOGGER.warn("[PigBehaviorMixin] Failed to add PigMeleeAttackGoal: {}", t2.getMessage());
            }
         }
      } catch (Throwable t) {
         sengokuFabric.LOGGER.warn("Failed to add neutral mob behavior to Pig: {}", t.getMessage());
      }
   }
}
