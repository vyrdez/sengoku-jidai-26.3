package com.shioh.sengoku.entity.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;

public class PatrolCautiousEngagementGoal extends Goal {
   private final Mob mob;
   private static final double WATCH_DISTANCE = 22.0;
   private static final double ENGAGE_DISTANCE = 8.0;
   private static final double ENGAGE_DISTANCE_AGGRESSIVE = 6.0;
   private int aggression_timer = 0;
   private static final int AGGRESSION_BUILDUP = 40;

   public PatrolCautiousEngagementGoal(Mob mob) {
      this.mob = mob;
      this.setFlags(EnumSet.noneOf(Flag.class));
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      if (target == null) {
         return false;
      } else if (!this.mob.entityTags().contains("sengoku_patrol")) {
         return false;
      } else {
         return !(target instanceof Player) ? false : target.isAlive();
      }
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         return !this.mob.entityTags().contains("sengoku_patrol") ? false : target instanceof Player;
      } else {
         return false;
      }
   }

   public void start() {
      this.aggression_timer = 0;
      this.mob.setAggressive(false);
   }

   public void stop() {
      this.aggression_timer = 0;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         double distSqr = this.mob.distanceToSqr(target);
         double engageDist = this.mob.isAggressive() ? 6.0 : 8.0;
         if (distSqr <= engageDist * engageDist) {
            this.mob.setAggressive(true);
            this.aggression_timer = 40;
         } else if (this.mob.isAggressive()) {
            this.aggression_timer--;
            if (this.aggression_timer <= 0 && distSqr > 484.0) {
               this.mob.setAggressive(false);
               this.aggression_timer = 0;
               this.mob.getNavigation().stop();
            }
         } else {
            if (distSqr <= 484.0) {
               double idealDist = 15.0;
               double currentDist = Math.sqrt(distSqr);
               if (currentDist < idealDist * 0.7) {
                  this.mob.getNavigation().stop();
               } else if (currentDist > idealDist * 1.3) {
                  this.mob.getNavigation().moveTo(target, 0.6);
               } else {
                  this.mob.getNavigation().stop();
               }
            } else {
               this.mob.setAggressive(false);
               this.aggression_timer = 0;
               this.mob.getNavigation().stop();
            }
         }
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
