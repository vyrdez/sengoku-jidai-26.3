package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.EnumSet;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;

public class PackFollowGoal extends Goal {
   private final MacaqueEntity macaque;
   private Mob leader;
   private final double speed;
   private final int searchRadius;

   public PackFollowGoal(MacaqueEntity macaque, double speed, int searchRadius) {
      this.macaque = macaque;
      this.speed = speed;
      this.searchRadius = searchRadius;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      try {
         if (this.macaque.isBaby()) {
            return false;
         }

         if (this.macaque.isSitting()) {
            return false;
         }

         Level level = this.macaque.level();
         BlockPos pos = this.macaque.blockPosition();
         double bestDist = Double.MAX_VALUE;
         Mob best = null;
         Iterator var6 = level.getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(this.searchRadius, 2.0, this.searchRadius))
            .iterator();

         while (true) {
            MacaqueEntity m;
            while (true) {
               if (!var6.hasNext()) {
                  if (best != null) {
                     this.leader = best;
                     return true;
                  }

                  return false;
               }

               MacaqueEntity ent = (MacaqueEntity)var6.next();
               if (ent != this.macaque) {
                  m = ent;
                  if (!m.isBaby() && !m.isSitting()) {
                     try {
                        if (m.getNavigation().isDone()) {
                           continue;
                        }
                     } catch (Throwable var15) {
                     }
                     break;
                  }
               }
            }

            double dx = m.getX() - this.macaque.getX();
            double dz = m.getZ() - this.macaque.getZ();
            double d = dx * dx + dz * dz;
            if (d < bestDist) {
               bestDist = d;
               best = m;
            }
         }
      } catch (Throwable var16) {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.leader == null) {
         return false;
      }

      if (!this.leader.isAlive()) {
         return false;
      }

      if (this.macaque.isSitting()) {
         return false;
      }

      double dx = this.leader.getX() - this.macaque.getX();
      double dz = this.leader.getZ() - this.macaque.getZ();
      double distSq = dx * dx + dz * dz;
      return distSq <= (this.searchRadius + 4) * (this.searchRadius + 4);
   }

   public void start() {
      try {
         if (this.leader != null && this.leader instanceof MacaqueEntity) {
            try {
               ((MacaqueEntity)this.leader).setPackSitting(false);
            } catch (Throwable var3) {
            }
         }

         try {
            this.macaque.setPackSitting(false);
         } catch (Throwable var2) {
         }
      } catch (Throwable var4) {
      }
   }

   public void stop() {
      this.leader = null;

      try {
         this.macaque.getNavigation().stop();
      } catch (Throwable var3) {
      }

      try {
         this.macaque.setPackSitting(true);
      } catch (Throwable var2) {
      }
   }

   public void tick() {
      if (this.leader != null) {
         try {
            PathNavigation nav = this.macaque.getNavigation();
            double lx = this.leader.getX();
            double ly = this.leader.getY();
            double lz = this.leader.getZ();
            double dx = lx - this.macaque.getX();
            double dz = lz - this.macaque.getZ();
            double distSq = dx * dx + dz * dz;
            if (distSq > 4.0) {
               try {
                  nav.moveTo(lx, ly, lz, this.speed);
               } catch (Throwable var16) {
               }
            } else {
               try {
                  nav.stop();
               } catch (Throwable var15) {
               }
            }
         } catch (Throwable var17) {
         }
      }
   }
}
