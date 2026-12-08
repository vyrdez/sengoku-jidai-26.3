package com.shioh.sengoku.ai;

import com.shioh.sengoku.entity.RedCrownedCraneEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class CraneCautiousTemptGoal extends Goal {
   private final RedCrownedCraneEntity crane;
   private Player targetPlayer;
   private final double fleeSpeed;
   private final double approachSpeed;
   private final double fleeDistance;
   private final double temptDistance;
   private int delayCounter;
   private static final double SLOW_APPROACH_THRESHOLD = 0.08;
   private static final double RUN_SPEED_THRESHOLD = 0.09;
   private static final double HORSE_MOVE_THRESHOLD = 0.02;
   private Vec3 lastVehiclePos = null;

   public CraneCautiousTemptGoal(RedCrownedCraneEntity crane, double fleeSpeed, double approachSpeed) {
      this.crane = crane;
      this.fleeSpeed = fleeSpeed;
      this.approachSpeed = approachSpeed;
      this.fleeDistance = 7.0;
      this.temptDistance = 12.0;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public CraneCautiousTemptGoal(RedCrownedCraneEntity crane, double approachSpeed) {
      this(crane, 1.4, approachSpeed);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public boolean canUse() {
      if (this.crane != null && this.crane.level() != null) {
         try {
            if (this.crane.isFlying()) {
               return false;
            }
         } catch (Throwable var2) {
         }

         this.targetPlayer = this.crane.level().getNearestPlayer(this.crane, this.temptDistance);
         return this.targetPlayer == null ? false : !this.targetPlayer.isCreative();
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.targetPlayer == null || !this.targetPlayer.isAlive()) {
         return false;
      }

      if (this.targetPlayer.isCreative()) {
         return false;
      }

      try {
         if (this.crane.isFlying()) {
            return false;
         }
      } catch (Throwable var2) {
      }

      return this.crane.distanceToSqr(this.targetPlayer) <= this.temptDistance * this.temptDistance;
   }

   public void start() {
      this.delayCounter = 0;
   }

   public void stop() {
      this.targetPlayer = null;

      try {
         this.crane.getNavigation().stop();
      } catch (Throwable var2) {
      }
   }

   public void tick() {
      if (this.targetPlayer != null) {
         for (Entity ent : this.crane
            .level()
            .getEntities(this.crane, this.crane.getBoundingBox().inflate(this.temptDistance), e -> e != this.crane && e.isAlive())) {
            boolean isHorseLike = ent instanceof AbstractHorse
               || ent.getVehicle() instanceof AbstractHorse
               || ent instanceof Player p && p.getVehicle() instanceof AbstractHorse;
            double hs = this.getEntityHorizontalSpeed(ent);
            double threshold = isHorseLike ? 0.02 : 0.09;
            double fleeCheckDistance = isHorseLike ? this.temptDistance : this.fleeDistance;
            if (hs > threshold && this.crane.distanceToSqr(ent) <= fleeCheckDistance * fleeCheckDistance) {
               try {
                  this.crane.fleeAwayFrom(ent);
               } catch (Throwable ignored) {
                  try {
                     this.crane.getNavigation().stop();
                  } catch (Throwable var17) {
                  }
               }

               return;
            }
         }

         try {
            this.crane.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
         } catch (Throwable var27) {
         }

         double distanceSq = this.crane.distanceToSqr(this.targetPlayer);
         double distance = Math.sqrt(distanceSq);
         boolean hasFood = this.isTemptingItem(this.targetPlayer.getMainHandItem()) || this.isTemptingItem(this.targetPlayer.getOffhandItem());
         double playerSpeed = this.getPlayerHorizontalSpeed(this.targetPlayer);
         boolean playerMovingSlow = playerSpeed < 0.08 || this.targetPlayer.isCrouching();
         boolean playerBeingGentle = hasFood && playerMovingSlow;
         Entity vehicle = this.targetPlayer.getVehicle();
         boolean playerIsSprinting;
         if (vehicle instanceof AbstractHorse) {
            Vec3 currentPos = vehicle.position();
            double measuredSpeed;
            if (this.lastVehiclePos != null) {
               measuredSpeed = currentPos.subtract(this.lastVehiclePos).horizontalDistance();
            } else {
               Vec3 vel = vehicle.getDeltaMovement();
               measuredSpeed = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
            }

            this.lastVehiclePos = currentPos;
            playerIsSprinting = measuredSpeed > 0.02;
         } else {
            this.lastVehiclePos = null;
            playerIsSprinting = this.targetPlayer.isSprinting() || playerSpeed > 0.09;
         }

         if (distance < this.fleeDistance && playerIsSprinting) {
            try {
               this.crane.fleeAwayFrom(this.targetPlayer);
            } catch (Throwable ignored) {
               try {
                  this.crane.getNavigation().stop();
               } catch (Throwable var19) {
               }
            }
         } else if (playerBeingGentle) {
            if (distance > 3.0) {
               if (this.delayCounter++ > 20) {
                  this.delayCounter = 0;

                  try {
                     this.crane.getNavigation().moveTo(this.targetPlayer, this.approachSpeed * 0.5);
                  } catch (Throwable var23) {
                  }
               }
            } else if (distance > 1.5) {
               if (this.delayCounter++ > 40) {
                  this.delayCounter = 0;

                  try {
                     this.crane.getNavigation().stop();
                  } catch (Throwable var22) {
                  }
               }
            } else {
               try {
                  this.crane.getNavigation().stop();
               } catch (Throwable var21) {
               }
            }
         } else if (distance < this.fleeDistance && playerIsSprinting) {
            try {
               this.crane.fleeAwayFrom(this.targetPlayer);
            } catch (Throwable ignored) {
               try {
                  this.crane.getNavigation().stop();
               } catch (Throwable var24) {
               }
            }
         } else {
            try {
               this.crane.getNavigation().stop();
            } catch (Throwable var26) {
            }
         }
      }
   }

   private double getPlayerHorizontalSpeed(Player p) {
      if (p == null) {
         return 0.0;
      }

      try {
         Entity vehicle = p.getVehicle();
         Vec3 vel;
         if (vehicle != null) {
            vel = vehicle.getDeltaMovement();
         } else {
            vel = p.getDeltaMovement();
         }

         return Math.sqrt(vel.x * vel.x + vel.z * vel.z);
      } catch (Throwable ignored) {
         Vec3 v = p.getDeltaMovement();
         return Math.sqrt(v.x * v.x + v.z * v.z);
      }
   }

   private double getEntityHorizontalSpeed(Entity e) {
      if (e == null) {
         return 0.0;
      }

      try {
         Entity vehicle = e.getVehicle();
         Vec3 vel = vehicle != null ? vehicle.getDeltaMovement() : e.getDeltaMovement();
         return Math.sqrt(vel.x * vel.x + vel.z * vel.z);
      } catch (Throwable ignored) {
         Vec3 v = e.getDeltaMovement();
         return Math.sqrt(v.x * v.x + v.z * v.z);
      }
   }

   private boolean isTemptingItem(ItemStack stack) {
      return stack.is(Items.COD) || stack.is(Items.SALMON);
   }
}
