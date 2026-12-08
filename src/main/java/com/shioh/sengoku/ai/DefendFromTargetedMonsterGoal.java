package com.shioh.sengoku.ai;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Monster;

public class DefendFromTargetedMonsterGoal extends TargetGoal {
   private final Mob mob;
   private final double scanRange;
   private LivingEntity targetMonster;

   public DefendFromTargetedMonsterGoal(Mob mob, double scanRange) {
      super(mob, false, false);
      this.mob = mob;
      this.scanRange = scanRange;
   }

   public boolean canUse() {
      if (this.mob.getTarget() != null) {
         return false;
      } else {
         List<Monster> nearbyMonsters = this.mob
            .level()
            .getEntitiesOfClass(
               Monster.class,
               this.mob.getBoundingBox().inflate(this.scanRange),
               monster -> monster != null && monster.isAlive() && monster.getTarget() == this.mob
            );
         if (!nearbyMonsters.isEmpty()) {
            this.targetMonster = (LivingEntity)nearbyMonsters.stream()
               .min((a, b) -> Double.compare(this.mob.distanceToSqr(a), this.mob.distanceToSqr(b)))
               .orElse(null);
            return this.targetMonster != null;
         } else {
            return false;
         }
      }
   }

   public void start() {
      if (this.targetMonster != null) {
         this.mob.setTarget(this.targetMonster);
      }

      super.start();
   }

   public boolean canContinueToUse() {
      LivingEntity currentTarget = this.mob.getTarget();
      return currentTarget != null && currentTarget.isAlive() ? !(this.mob.distanceToSqr(currentTarget) > this.scanRange * this.scanRange) : false;
   }

   public void stop() {
      this.targetMonster = null;
      super.stop();
   }
}
