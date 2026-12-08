package com.shioh.sengoku.ai;

import com.shioh.sengoku.util.EntityVisibility;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.phys.AABB;

public class DefendAlliesTargetGoal<T extends Mob> extends TargetGoal {
   private final T mob;
   private final double radius;
   private LivingEntity attacker;
   private int lastAlertTick;

   public DefendAlliesTargetGoal(T mob, double radius) {
      super(mob, false, true);
      this.mob = mob;
      this.radius = radius;
   }

   public boolean canUse() {
      LivingEntity current = this.mob.getTarget();
      if (current != null && current.isAlive()) {
         return false;
      }

      AABB box = this.mob.getBoundingBox().inflate(this.radius, this.radius / 2.0, this.radius);
      List<LivingEntity> nearby = this.mob.level().getEntitiesOfClass(LivingEntity.class, box);
      Iterator var4 = nearby.iterator();

      while (true) {
         LivingEntity ally;
         LivingEntity lastAttacker;
         while (true) {
            if (!var4.hasNext()) {
               return false;
            }

            ally = (LivingEntity)var4.next();
            if (ally != this.mob && ally instanceof Mob && this.mob.isAlliedTo(ally)) {
               lastAttacker = ally.getLastHurtByMob();
               if (lastAttacker != null && lastAttacker.isAlive() && !this.mob.isAlliedTo(lastAttacker)) {
                  try {
                     if (!EntityVisibility.canDetect(this.mob, lastAttacker)) {
                        continue;
                     }
                  } catch (Throwable var8) {
                  }
                  break;
               }
            }
         }

         int ts = ally.getLastHurtByMobTimestamp();
         if (ts > this.lastAlertTick && this.mob.canAttack(lastAttacker)) {
            this.attacker = lastAttacker;
            this.lastAlertTick = ts;
            return true;
         }
      }
   }

   public void start() {
      if (this.attacker != null) {
         this.mob.setTarget(this.attacker);
      }

      super.start();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      return target != null && target.isAlive() && !this.mob.isAlliedTo(target);
   }
}
