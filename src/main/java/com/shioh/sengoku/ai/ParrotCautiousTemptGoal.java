package com.shioh.sengoku.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class ParrotCautiousTemptGoal extends Goal {
   private final Parrot parrot;
   private Player targetPlayer;
   private final double fleeSpeed;
   private final double approachSpeed;
   private final double fleeDistance;
   private final double temptDistance;
   private int delayCounter;
   private static final double SLOW_APPROACH_THRESHOLD = 0.08;
   private static final double SPRINT_THRESHOLD = 0.15;

   public ParrotCautiousTemptGoal(Parrot parrot, double fleeSpeed, double approachSpeed) {
      this.parrot = parrot;
      this.fleeSpeed = fleeSpeed;
      this.approachSpeed = approachSpeed;
      this.fleeDistance = 7.0;
      this.temptDistance = 12.0;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.parrot.isTame()) {
         return false;
      }

      this.targetPlayer = this.parrot.level().getNearestPlayer(this.parrot, this.temptDistance);
      return this.targetPlayer != null && this.targetPlayer.isCreative() ? false : this.targetPlayer != null;
   }

   public boolean canContinueToUse() {
      if (this.parrot.isTame()) {
         return false;
      }

      if (this.targetPlayer == null || !this.targetPlayer.isAlive()) {
         return false;
      }

      if (this.targetPlayer.isCreative()) {
         return false;
      }

      double distance = this.parrot.distanceTo(this.targetPlayer);
      boolean hasFood = this.isTemptingItem(this.targetPlayer.getMainHandItem()) || this.isTemptingItem(this.targetPlayer.getOffhandItem());
      Vec3 playerVelocity = this.targetPlayer.getDeltaMovement();
      double playerSpeed = Math.sqrt(playerVelocity.x * playerVelocity.x + playerVelocity.z * playerVelocity.z);
      boolean playerMovingSlow = playerSpeed < 0.08 || this.targetPlayer.isCrouching();
      return distance < 2.0 && hasFood && playerMovingSlow ? false : this.parrot.distanceToSqr(this.targetPlayer) <= this.temptDistance * this.temptDistance;
   }

   public void start() {
      this.delayCounter = 0;
   }

   public void stop() {
      this.targetPlayer = null;
      this.parrot.getNavigation().stop();
   }

   public void tick() {
      this.parrot.getLookControl().setLookAt(this.targetPlayer, this.parrot.getMaxHeadYRot() + 20, this.parrot.getMaxHeadXRot());
      double distanceSq = this.parrot.distanceToSqr(this.targetPlayer);
      double distance = Math.sqrt(distanceSq);
      boolean hasFood = this.isTemptingItem(this.targetPlayer.getMainHandItem()) || this.isTemptingItem(this.targetPlayer.getOffhandItem());
      Vec3 playerVelocity = this.targetPlayer.getDeltaMovement();
      double playerSpeed = Math.sqrt(playerVelocity.x * playerVelocity.x + playerVelocity.z * playerVelocity.z);
      boolean playerMovingSlow = playerSpeed < 0.08 || this.targetPlayer.isCrouching();
      boolean playerBeingGentle = hasFood && playerMovingSlow;
      boolean playerMovingTooFast = playerSpeed > 0.15 || this.targetPlayer.isSprinting();
      if (distance < this.fleeDistance && playerMovingTooFast) {
         this.fleeFast();
      } else {
         if (playerBeingGentle) {
            if (distance > 3.0) {
               if (this.delayCounter++ > 20) {
                  this.delayCounter = 0;
                  this.parrot.getNavigation().moveTo(this.targetPlayer, this.approachSpeed * 0.5);
               }
            } else if (distance > 1.5) {
               if (this.delayCounter++ > 40) {
                  this.delayCounter = 0;
                  this.parrot.getNavigation().stop();
               }
            } else {
               this.parrot.getNavigation().stop();
            }
         } else if (distance < this.fleeDistance) {
            this.flee();
         } else {
            this.parrot.getNavigation().stop();
         }
      }
   }

   private void flee() {
      Vec3 fleeDirection = this.parrot.position().subtract(this.targetPlayer.position()).normalize();
      Vec3 fleeTarget = this.parrot.position().add(fleeDirection.scale(6.0));
      this.parrot.getNavigation().moveTo(fleeTarget.x, this.parrot.getY(), fleeTarget.z, this.fleeSpeed);
   }

   private void fleeFast() {
      Vec3 fleeDirection = this.parrot.position().subtract(this.targetPlayer.position()).normalize();
      Vec3 fleeTarget = this.parrot.position().add(fleeDirection.scale(12.0));
      this.parrot.getNavigation().moveTo(fleeTarget.x, this.parrot.getY(), fleeTarget.z, this.fleeSpeed * 2.0);
   }

   private boolean isTemptingItem(ItemStack stack) {
      return stack.is(Items.WHEAT_SEEDS)
         || stack.is(Items.MELON_SEEDS)
         || stack.is(Items.PUMPKIN_SEEDS)
         || stack.is(Items.BEETROOT_SEEDS)
         || stack.is(Items.TORCHFLOWER_SEEDS)
         || stack.is(Items.PITCHER_POD);
   }
}
