package com.shioh.sengoku.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public class LlamaCautiousTemptGoal extends Goal {
   private final Llama llama;
   private Player targetPlayer;
   private final double fleeSpeed;
   private final double approachSpeed;
   private static final double FLEE_DISTANCE = 8.0;
   private static final double TEMPT_DISTANCE = 10.0;
   private static final double MIN_DISTANCE = 1.5;
   private static final double MAX_APPROACH_SPEED = 0.25;
   private int fleeTime = 0;
   private int calmTime = 0;

   public LlamaCautiousTemptGoal(Llama llama, double fleeSpeed, double approachSpeed) {
      this.llama = llama;
      this.fleeSpeed = fleeSpeed;
      this.approachSpeed = approachSpeed;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.llama.isTamed()) {
         return false;
      }

      if (this.llama.getOwnerReference() != null) {
         return false;
      }

      if (this.llama.isVehicle()) {
         return false;
      }

      if (this.llama.isLeashed()) {
         return false;
      }

      this.targetPlayer = this.llama.level().getNearestPlayer(this.llama.getX(), this.llama.getY(), this.llama.getZ(), 8.0, false);
      if (this.targetPlayer == null) {
         return false;
      }

      if (this.targetPlayer.isCreative()) {
         return false;
      }

      double distance = this.llama.distanceTo(this.targetPlayer);
      boolean hasWheat = this.targetPlayer.getMainHandItem().is(Items.WHEAT) || this.targetPlayer.getOffhandItem().is(Items.WHEAT);
      double playerSpeed = Math.sqrt(
         this.targetPlayer.getDeltaMovement().x * this.targetPlayer.getDeltaMovement().x
            + this.targetPlayer.getDeltaMovement().z * this.targetPlayer.getDeltaMovement().z
      );
      return !hasWheat || !(playerSpeed < 0.25) || !(distance < 1.5);
   }

   public boolean canContinueToUse() {
      return this.canUse();
   }

   public void start() {
      this.fleeTime = 0;
      this.calmTime = 0;
   }

   public void stop() {
      this.targetPlayer = null;
      this.llama.getNavigation().stop();
      this.fleeTime = 0;
      this.calmTime = 0;
   }

   public void tick() {
      if (this.targetPlayer != null) {
         double distance = this.llama.distanceTo(this.targetPlayer);
         boolean hasFood = this.targetPlayer.getMainHandItem().is(Items.WHEAT) || this.targetPlayer.getOffhandItem().is(Items.WHEAT);
         double playerSpeed = Math.sqrt(
            this.targetPlayer.getDeltaMovement().x * this.targetPlayer.getDeltaMovement().x
               + this.targetPlayer.getDeltaMovement().z * this.targetPlayer.getDeltaMovement().z
         );
         boolean movingSlowly = playerSpeed < 0.25;
         this.llama.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
         if (hasFood && movingSlowly && distance < 10.0) {
            this.fleeTime = 0;
            this.calmTime++;
            if (distance > 1.5) {
               this.llama.getNavigation().moveTo(this.targetPlayer, this.approachSpeed);
            } else {
               this.llama.getNavigation().stop();
            }
         } else if (distance < 8.0) {
            this.calmTime = 0;
            this.fleeTime++;
            if (this.fleeTime > 3) {
               double dx = this.llama.getX() - this.targetPlayer.getX();
               double dz = this.llama.getZ() - this.targetPlayer.getZ();
               double length = Math.sqrt(dx * dx + dz * dz);
               if (length > 0.001) {
                  dx /= length;
                  dz /= length;
                  double fleeX = this.llama.getX() + dx * 32.0;
                  double fleeZ = this.llama.getZ() + dz * 32.0;
                  this.llama.getNavigation().moveTo(fleeX, this.llama.getY(), fleeZ, this.fleeSpeed);
               }
            }
         } else {
            this.llama.getNavigation().stop();
            this.fleeTime = 0;
            this.calmTime = 0;
         }
      }
   }
}
