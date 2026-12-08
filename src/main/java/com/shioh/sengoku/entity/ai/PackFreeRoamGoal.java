package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.EnumSet;
import java.util.Random;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class PackFreeRoamGoal extends Goal {
   private final MacaqueEntity macaque;
   private final double speed;
   private final int radius;
   private final Random rand = new Random();
   private int roamTicks = 0;

   public PackFreeRoamGoal(MacaqueEntity macaque, double speed, int radius) {
      this.macaque = macaque;
      this.speed = speed;
      this.radius = radius;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      try {
         if (!this.macaque.isPackSitting()) {
            return false;
         } else if (this.macaque.isSitting()) {
            return false;
         } else {
            return this.macaque.isGrooming() || this.macaque.isBeingGroomed() ? false : this.macaque.getNavigation().isDone();
         }
      } catch (Throwable var2) {
         return false;
      }
   }

   public boolean canContinueToUse() {
      try {
         if (this.macaque.isSitting()) {
            return false;
         } else {
            return !this.macaque.isGrooming() && !this.macaque.isBeingGroomed() ? this.roamTicks > 0 : false;
         }
      } catch (Throwable var2) {
         return false;
      }
   }

   public void start() {
      this.roamTicks = 20 * (5 + this.rand.nextInt(11));
      this.pickTargetAndMove();
   }

   private void pickTargetAndMove() {
      try {
         double tx = this.macaque.getX() + (this.macaque.getRandom().nextDouble() * 2.0 - 1.0) * this.radius;
         double tz = this.macaque.getZ() + (this.macaque.getRandom().nextDouble() * 2.0 - 1.0) * this.radius;
         double ty = this.macaque.getY();
         this.macaque.getNavigation().moveTo(tx, ty, tz, this.speed);
      } catch (Throwable var7) {
      }
   }

   public void tick() {
      try {
         this.roamTicks--;
         if (this.roamTicks > 0 && this.macaque.getNavigation().isDone()) {
            this.pickTargetAndMove();
         }
      } catch (Throwable var2) {
      }
   }

   public void stop() {
      try {
         this.macaque.getNavigation().stop();
      } catch (Throwable var2) {
      }

      this.roamTicks = 0;
   }
}
