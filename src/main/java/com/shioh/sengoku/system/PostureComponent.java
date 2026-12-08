package com.shioh.sengoku.system;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class PostureComponent {
   private final LivingEntity entity;
   private int posture;
   private int maxPosture;
   private int cooldownTicks;
   private boolean broken;
   private long breakExpiryGameTime = -1L;

   public PostureComponent(LivingEntity entity, int maxPosture) {
      this.entity = entity;
      this.maxPosture = maxPosture;
      this.posture = maxPosture;
      this.cooldownTicks = 0;
      this.broken = false;
   }

   public void damage(int amount) {
      if (!this.broken) {
         this.posture -= amount;
         if (this.posture <= 0) {
            this.breakPosture();
         }
      }
   }

   private void breakPosture() {
      this.broken = true;
      this.cooldownTicks = 100;
      this.posture = 0;

      try {
         this.breakExpiryGameTime = this.entity.level().getGameTime() + 100L;
      } catch (Throwable ignored) {
         this.breakExpiryGameTime = -1L;
      }
   }

   public void tick() {
      if (this.entity instanceof Player) {
         if (this.broken) {
            if (this.cooldownTicks > 0) {
               this.cooldownTicks--;
            } else {
               this.reset();
            }
         } else {
            try {
               if (!this.entity.isUsingItem() && this.posture < this.maxPosture) {
                  this.posture++;
               }
            } catch (Throwable ignored) {
               if (this.posture < this.maxPosture) {
                  this.posture++;
               }
            }
         }
      } else if (this.broken) {
         if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
         } else {
            this.reset();
         }
      } else {
         boolean isDummy = this.entity instanceof Mob mobEntity && mobEntity.entityTags().contains("dummy");
         if (!isDummy && this.posture < this.maxPosture && this.entity.level().getGameTime() % 10L == 0L) {
            this.posture++;
         }
      }
   }

   private void reset() {
      this.posture = this.maxPosture;
      this.broken = false;
      this.cooldownTicks = 0;
      this.breakExpiryGameTime = -1L;
   }

   public void restoreToFull() {
      this.posture = this.maxPosture;
      this.broken = false;
      this.cooldownTicks = 0;
      this.breakExpiryGameTime = -1L;
   }

   public void setMaxPosture(int maxPosture) {
      this.maxPosture = Math.max(1, maxPosture);
      if (this.broken) {
         this.posture = 0;
      } else {
         this.posture = Math.min(this.posture, this.maxPosture);
      }
   }

   public boolean isBroken() {
      if (this.broken && this.breakExpiryGameTime >= 0L) {
         try {
            if (this.entity.level().getGameTime() >= this.breakExpiryGameTime) {
               this.reset();
            }
         } catch (Throwable var2) {
         }
      }

      return this.broken;
   }

   public int getPosture() {
      return this.posture;
   }

   public int getMaxPosture() {
      return this.maxPosture;
   }
}
