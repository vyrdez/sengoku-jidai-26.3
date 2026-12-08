package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.equine.Llama;

public class MountLlamaGoal extends Goal {
   private final MacaqueEntity macaque;
   private Llama targetLlama;
   private int cooldown = 0;
   private int mountTicks = 0;
   private final int maxMountTicks;
   private final double approachSpeed;
   private final double rideDurationChance;
   private final double searchRadius;

   public MountLlamaGoal(MacaqueEntity macaque, double approachSpeed, double searchRadius, int maxMountTicks, double rideChance) {
      this.macaque = macaque;
      this.maxMountTicks = maxMountTicks;
      this.approachSpeed = approachSpeed;
      this.rideDurationChance = rideChance;
      this.searchRadius = searchRadius;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      try {
         if (this.macaque.isBaby()) {
            return false;
         }

         if (!this.macaque.isGrooming() && !this.macaque.isBeingGroomed()) {
            if (this.macaque.isVehicle()) {
               return false;
            }

            if (this.cooldown > 0) {
               return false;
            }

            if (this.macaque.level().isClientSide()) {
               return false;
            }

            if (this.macaque.getRandom().nextDouble() > this.rideDurationChance) {
               return false;
            }

            List<Llama> nearby = this.macaque
               .level()
               .getEntitiesOfClass(Llama.class, this.macaque.getBoundingBox().inflate(this.searchRadius, 2.0, this.searchRadius));
            Llama best = null;
            double bestDist = Double.MAX_VALUE;

            for (Llama l : nearby) {
               if (l.isAlive() && l.getFirstPassenger() == null) {
                  double dx = l.getX() - this.macaque.getX();
                  double dz = l.getZ() - this.macaque.getZ();
                  double d2 = dx * dx + dz * dz;
                  if (d2 < bestDist) {
                     best = l;
                     bestDist = d2;
                  }
               }
            }

            if (best == null) {
               return false;
            }

            this.targetLlama = best;
            return true;
         } else {
            return false;
         }
      } catch (Throwable var13) {
         return false;
      }
   }

   public void start() {
      this.mountTicks = 0;
      if (this.targetLlama != null) {
         try {
            this.macaque.getNavigation().moveTo(this.targetLlama, this.approachSpeed);
         } catch (Throwable var2) {
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.targetLlama == null) {
         return false;
      }

      if (!this.targetLlama.isAlive()) {
         return false;
      }

      if (this.macaque.isVehicle()) {
         return true;
      }

      try {
         return !this.macaque.getNavigation().isDone();
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void tick() {
      if (this.cooldown > 0) {
         this.cooldown--;
      }

      this.mountTicks++;

      try {
         if (this.targetLlama == null) {
            return;
         }

         if (!this.macaque.isVehicle()) {
            double dx = this.targetLlama.getX() - this.macaque.getX();
            double dz = this.targetLlama.getZ() - this.macaque.getZ();
            double distSq = dx * dx + dz * dz;
            if (distSq <= 2.25) {
               this.macaque.startRiding(this.targetLlama, true, false);
            } else {
               try {
                  this.macaque.getNavigation().moveTo(this.targetLlama, this.approachSpeed);
               } catch (Throwable var10) {
               }
            }
         } else if (this.mountTicks >= this.maxMountTicks) {
            try {
               this.macaque.stopRiding();
            } catch (Throwable var9) {
            }

            this.cooldown = 600;
            this.targetLlama = null;
         }

         if (this.mountTicks > 400) {
            try {
               if (!this.macaque.isVehicle()) {
                  this.macaque.getNavigation().stop();
               }
            } catch (Throwable var8) {
            }

            this.cooldown = 200;
            this.targetLlama = null;
         }
      } catch (Throwable var11) {
      }
   }

   public void stop() {
      this.targetLlama = null;
   }
}
