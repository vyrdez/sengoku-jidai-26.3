package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class PackWanderGoal extends Goal {
   private final MacaqueEntity macaque;
   private final double speed;
   private final int radius;
   private final Random rand = new Random();
   private int roamTicks = 0;
   private int roamMaxTicks = 0;
   private int roamCooldown = 0;

   public PackWanderGoal(MacaqueEntity macaque, double speed, int radius) {
      this.macaque = macaque;
      this.speed = speed;
      this.radius = radius;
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

         if (this.roamCooldown > 0) {
            this.roamCooldown--;
         }

         List<MacaqueEntity> nearby = this.macaque
            .level()
            .getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(this.radius, 2.0, this.radius));
         int count = 0;
         boolean anyMoving = false;
         int packSittingCount = 0;

         for (MacaqueEntity m : nearby) {
            if (m != this.macaque && !m.isBaby()) {
               count++;

               try {
                  if (!m.getNavigation().isDone()) {
                     anyMoving = true;
                  }
               } catch (Throwable var9) {
               }

               try {
                  if (m.isPackSitting()) {
                     packSittingCount++;
                  }
               } catch (Throwable var8) {
               }
            }
         }

         if (count < 1) {
            return false;
         }

         boolean packMostlySitting = packSittingCount > count / 2;
         if (packMostlySitting) {
            if (this.macaque.isGrooming() || this.macaque.isBeingGroomed()) {
               return false;
            } else if (this.roamCooldown == 0 && this.macaque.getRandom().nextInt(120) == 0) {
               this.roamMaxTicks = 20 * (5 + this.rand.nextInt(11));
               this.roamTicks = this.roamMaxTicks;
               return true;
            } else {
               return false;
            }
         } else {
            return anyMoving ? false : this.macaque.getRandom().nextInt(800) == 0;
         }
      } catch (Throwable var10) {
         return false;
      }
   }

   public boolean canContinueToUse() {
      try {
         if (this.macaque.isSitting()) {
            return false;
         }

         if (this.roamTicks > 0) {
            return true;
         }

         if (!this.macaque.getNavigation().isDone()) {
            return true;
         }
      } catch (Throwable var2) {
      }

      return false;
   }

   public void start() {
      try {
         double tx = this.macaque.getX() + (this.macaque.getRandom().nextDouble() * 2.0 - 1.0) * this.radius;
         double tz = this.macaque.getZ() + (this.macaque.getRandom().nextDouble() * 2.0 - 1.0) * this.radius;
         double ty = this.macaque.getY();

         try {
            this.macaque.getNavigation().moveTo(tx, ty, tz, this.speed);
         } catch (Throwable var12) {
         }

         try {
            this.macaque.setPackSitting(false);
         } catch (Throwable var11) {
         }

         try {
            for (MacaqueEntity m : this.macaque
               .level()
               .getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(this.radius, 2.0, this.radius))) {
               if (m != this.macaque) {
                  try {
                     m.setPackSitting(false);
                  } catch (Throwable var10) {
                  }
               }
            }
         } catch (Throwable var13) {
         }
      } catch (Throwable var14) {
      }
   }

   public void stop() {
      try {
         this.macaque.getNavigation().stop();
      } catch (Throwable var10) {
      }

      try {
         List<MacaqueEntity> list = this.macaque
            .level()
            .getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(this.radius, 2.0, this.radius));
         List<MacaqueEntity> adults = new ArrayList<>();
         Iterator toSit = list.iterator();

         label70:
         while (true) {
            MacaqueEntity m;
            while (true) {
               if (!toSit.hasNext()) {
                  if (!adults.isEmpty()) {
                     Collections.shuffle(adults, this.rand);
                     int toSitx = (adults.size() + 1) / 2;

                     for (int i = 0; i < adults.size(); i++) {
                        MacaqueEntity mx = adults.get(i);

                        try {
                           mx.setPackSitting(true);
                           if (i < toSitx) {
                              mx.setSitting(true);
                              mx.getNavigation().stop();
                           } else {
                              mx.setSitting(false);
                           }
                        } catch (Throwable var9) {
                        }
                     }
                  }

                  try {
                     this.macaque.setPackSitting(true);
                  } catch (Throwable var8) {
                  }
                  break label70;
               }

               m = (MacaqueEntity)toSit.next();
               if (m != this.macaque) {
                  try {
                     if (m.isBaby()) {
                        continue;
                     }
                     break;
                  } catch (Throwable ignored) {
                  }
               }
            }

            adults.add(m);
         }
      } catch (Throwable var12) {
      }

      try {
         this.roamCooldown = 100 + this.rand.nextInt(200);
      } catch (Throwable var7) {
      }
   }

   public void tick() {
      try {
         if (this.roamTicks > 0) {
            this.roamTicks--;

            try {
               if (this.macaque.getNavigation().isDone()) {
                  double tx = this.macaque.getX() + (this.macaque.getRandom().nextDouble() * 2.0 - 1.0) * this.radius;
                  double tz = this.macaque.getZ() + (this.macaque.getRandom().nextDouble() * 2.0 - 1.0) * this.radius;
                  double ty = this.macaque.getY();
                  this.macaque.getNavigation().moveTo(tx, ty, tz, this.speed);
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }
   }
}
