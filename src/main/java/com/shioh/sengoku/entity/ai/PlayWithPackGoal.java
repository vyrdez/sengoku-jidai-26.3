package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.EnumSet;
import java.util.Random;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;

public class PlayWithPackGoal extends Goal {
   private final MacaqueEntity macaque;
   private MacaqueEntity target;
   private int playTicks = 0;
   private final int maxPlayTicks = 60;
   private final int cooldownMax = 200;
   private int cooldown = 0;
   private final double speed;
   private final int searchRadius;

   public PlayWithPackGoal(MacaqueEntity macaque, double speed, int searchRadius) {
      this.macaque = macaque;
      this.speed = speed;
      this.searchRadius = searchRadius;
      this.setFlags(EnumSet.of(Flag.MOVE));
      this.cooldown = new Random().nextInt(200);
   }

   public boolean canUse() {
      try {
         if (this.cooldown > 0) {
            this.cooldown--;
            return false;
         }

         if (this.macaque.isSitting()) {
            return false;
         }

         Level level = this.macaque.level();

         for (MacaqueEntity e : level.getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(this.searchRadius, 1.5, this.searchRadius))) {
            if (e != this.macaque) {
               MacaqueEntity m = e;
               if (!m.isPlaying()) {
                  this.target = m;
                  return true;
               }
            }
         }
      } catch (Throwable var5) {
      }

      return false;
   }

   public void start() {
      this.playTicks = 0;

      try {
         this.macaque.setPlaying(true);
      } catch (Throwable var3) {
      }

      try {
         if (this.target != null) {
            this.target.setPlaying(true);
         }
      } catch (Throwable var2) {
      }
   }

   public boolean canContinueToUse() {
      if (this.target == null) {
         return false;
      }

      if (!this.target.isAlive()) {
         return false;
      }

      if (this.playTicks >= 60) {
         return false;
      }

      double dx = this.target.getX() - this.macaque.getX();
      double dz = this.target.getZ() - this.macaque.getZ();
      double distSq = dx * dx + dz * dz;
      return distSq <= (this.searchRadius + 4) * (this.searchRadius + 4);
   }

   public void tick() {
      this.playTicks++;

      try {
         PathNavigation nav = this.macaque.getNavigation();
         double tx = this.target.getX();
         double ty = this.target.getY();
         double tz = this.target.getZ();
         if (this.macaque.distanceToSqr(this.target) > 2.0) {
            try {
               nav.moveTo(tx, ty, tz, this.speed);
            } catch (Throwable var10) {
            }
         } else {
            try {
               nav.stop();
            } catch (Throwable var9) {
            }
         }
      } catch (Throwable var11) {
      }

      if (this.playTicks >= 60) {
         this.cooldown = 200 + this.macaque.getRandom().nextInt(200);
      }
   }

   public void stop() {
      try {
         this.macaque.setPlaying(false);
      } catch (Throwable var3) {
      }

      try {
         if (this.target != null) {
            this.target.setPlaying(false);
         }
      } catch (Throwable var2) {
      }

      this.target = null;
      this.playTicks = 0;
   }
}
