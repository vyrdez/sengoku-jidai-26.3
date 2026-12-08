package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.MacaqueEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;

public class SitGoal extends Goal {
   private final MacaqueEntity macaque;
   private int sitTime;
   private int sitCooldown;

   public SitGoal(MacaqueEntity macaque) {
      this.macaque = macaque;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.sitCooldown > 0) {
         return false;
      } else if (!this.macaque.onGround()) {
         return false;
      } else if (this.macaque.isInWater() || this.macaque.isInLava()) {
         return false;
      } else {
         return !this.macaque.getNavigation().isDone() ? false : ThreadLocalRandom.current().nextFloat() < 0.45F && !this.macaque.isSitting();
      }
   }

   public boolean canContinueToUse() {
      return this.macaque.isSitting() && this.sitTime > 0;
   }

   public void start() {
      this.sitTime = 20 * (10 + ThreadLocalRandom.current().nextInt(41));
      this.macaque.getNavigation().stop();
      this.macaque.setDeltaMovement(Vec3.ZERO);
      this.macaque.setNoGravity(true);
      this.macaque.setSitting(true);

      try {
         int radius = 12;
         List<MacaqueEntity> list = this.macaque.level().getEntitiesOfClass(MacaqueEntity.class, this.macaque.getBoundingBox().inflate(radius, 2.0, radius));
         List<MacaqueEntity> adults = new ArrayList<>();
         Iterator toSit = list.iterator();

         while (true) {
            MacaqueEntity m;
            while (true) {
               if (!toSit.hasNext()) {
                  if (!adults.isEmpty()) {
                     Collections.shuffle(adults);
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

                  return;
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
      } catch (Throwable var11) {
      }
   }

   public void stop() {
      this.macaque.setSitting(false);
      this.sitCooldown = 20 * (30 + ThreadLocalRandom.current().nextInt(61));
      this.macaque.setNoGravity(false);

      try {
         this.macaque.setPackSitting(false);
      } catch (Throwable var2) {
      }
   }

   public void tick() {
      if (this.sitTime > 0) {
         this.sitTime--;
      }

      if (this.sitCooldown > 0) {
         this.sitCooldown--;
      }

      if (this.macaque.isSitting()) {
         if (!this.macaque.getNavigation().isDone()) {
            this.macaque.setSitting(false);
            this.macaque.setNoGravity(false);
         } else {
            double dx = this.macaque.getDeltaMovement().x;
            double dy = this.macaque.getDeltaMovement().y;
            double dz = this.macaque.getDeltaMovement().z;
            if (dx * dx + dy * dy + dz * dz > 1.0E-6) {
               this.macaque.setSitting(false);
               this.macaque.setNoGravity(false);
            }
         }
      }
   }
}
