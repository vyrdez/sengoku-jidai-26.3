package com.shioh.sengoku.entity.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;

public class CircleStrafeGoal extends Goal {
   private final Mob mob;
   private final double speedModifier;
   private boolean strafingClockwise;
   private boolean strafingBackwards;
   private int strafingTime = -1;
   private boolean resting = false;
   private int phaseTime = 0;
   private static final int MIN_REST_TICKS = 30;
   private static final int MAX_REST_TICKS = 60;
   private static final int MIN_STRAFE_TICKS = 40;
   private static final int MAX_STRAFE_TICKS = 80;

   public CircleStrafeGoal(Mob mob, double speedModifier) {
      this.mob = mob;
      this.speedModifier = speedModifier;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public CircleStrafeGoal(Mob mob) {
      this(mob, 1.0);
   }

   public boolean canUse() {
      if (this.mob.isPassenger()) {
         return false;
      }

      LivingEntity target = this.mob.getTarget();
      return target == null || !target.isAlive() ? false : !(target instanceof Villager) && !(target instanceof WanderingTrader);
   }

   public boolean canContinueToUse() {
      if (this.mob.isPassenger()) {
         return false;
      }

      LivingEntity target = this.mob.getTarget();
      return target == null || !target.isAlive() ? false : !(target instanceof Villager) && !(target instanceof WanderingTrader);
   }

   public void start() {
      super.start();
      this.strafingClockwise = this.mob.getRandom().nextBoolean();
      this.strafingBackwards = this.mob.getRandom().nextBoolean();
      this.strafingTime = 0;
      this.resting = true;
      this.phaseTime = 30 + this.mob.getRandom().nextInt(31);
   }

   public void stop() {
      this.strafingTime = -1;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         if (target instanceof Villager || target instanceof WanderingTrader) {
            this.stop();
         } else if (this.mob.isPassenger()) {
            this.stop();
         } else {
            double distSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
            boolean canSeeTarget = this.mob.getSensing().hasLineOfSight(target);
            if (canSeeTarget) {
               this.strafingTime++;
            } else {
               this.strafingTime = 0;
            }

            if (this.strafingTime >= 20) {
               if (this.mob.getRandom().nextDouble() < 0.3) {
                  this.strafingClockwise = !this.strafingClockwise;
               }

               if (this.mob.getRandom().nextDouble() < 0.3) {
                  this.strafingBackwards = !this.strafingBackwards;
               }

               this.strafingTime = 0;
            }

            if (this.phaseTime > 0) {
               this.phaseTime--;
            }

            if (this.phaseTime <= 0) {
               this.resting = !this.resting;
               if (this.resting) {
                  this.phaseTime = 30 + this.mob.getRandom().nextInt(31);
               } else {
                  this.phaseTime = 40 + this.mob.getRandom().nextInt(41);
                  this.strafingClockwise = this.mob.getRandom().nextBoolean();
                  this.strafingBackwards = this.mob.getRandom().nextBoolean();
               }
            }

            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.resting) {
               if (distSq < 4.0) {
                  this.mob.getMoveControl().strafe(-0.2F, 0.0F);
               }
            } else {
               if (distSq < 49.0 && distSq > 9.0) {
                  this.mob.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
               }
            }
         }
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
