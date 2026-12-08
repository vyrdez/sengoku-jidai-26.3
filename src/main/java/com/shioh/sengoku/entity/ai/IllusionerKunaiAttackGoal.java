package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.KunaiEntity;
import com.shioh.sengoku.registry.ParticleRegistry;
import java.util.EnumSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class IllusionerKunaiAttackGoal extends Goal {
   private final Mob attacker;
   private final double speedModifier;
   private int attackIntervalMin;
   private final float attackRadiusSqr;
   private int attackTime = -1;
   private int seeTime;
   private boolean strafingClockwise;
   private boolean strafingBackwards;
   private static final int WINDUP_TICKS = 5;
   private boolean windupPlayed = false;
   private int strafingTime = -1;

   public IllusionerKunaiAttackGoal(Mob attacker, double speedModifier, int attackInterval, float attackRadius) {
      this.attacker = attacker;
      this.speedModifier = speedModifier;
      this.attackIntervalMin = attackInterval;
      this.attackRadiusSqr = attackRadius * attackRadius;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public void forceImmediateAttack() {
      this.attackTime = 1;
   }

   public boolean canUse() {
      return this.attacker.getTarget() != null;
   }

   public boolean canContinueToUse() {
      return this.canUse() || !this.attacker.getNavigation().isDone();
   }

   public void start() {
      super.start();
      this.attacker.setAggressive(true);
   }

   public void stop() {
      super.stop();
      this.attacker.setAggressive(false);
      this.seeTime = 0;
      this.attackTime = -1;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.attacker.getTarget();
      if (target != null) {
         double distanceToTarget = this.attacker.distanceToSqr(target.getX(), target.getY(), target.getZ());
         boolean canSeeTarget = this.attacker.getSensing().hasLineOfSight(target);
         if (canSeeTarget) {
            this.seeTime++;
         } else {
            this.seeTime = 0;
         }

         if (distanceToTarget > this.attackRadiusSqr && canSeeTarget) {
            this.attacker.getNavigation().moveTo(target, this.speedModifier);
            this.strafingTime = -1;
         } else if (distanceToTarget < this.attackRadiusSqr * 0.75F) {
            this.attacker.getNavigation().stop();
            this.strafingTime++;
         } else {
            this.attacker.getNavigation().stop();
            this.strafingTime = -1;
         }

         if (this.strafingTime >= 20) {
            if (this.attacker.getRandom().nextFloat() < 0.3) {
               this.strafingClockwise = !this.strafingClockwise;
            }

            if (this.attacker.getRandom().nextFloat() < 0.3) {
               this.strafingBackwards = !this.strafingBackwards;
            }

            this.strafingTime = 0;
         }

         if (this.strafingTime > -1) {
            if (distanceToTarget > this.attackRadiusSqr * 0.75F) {
               this.strafingBackwards = false;
            } else if (distanceToTarget < this.attackRadiusSqr * 0.25F) {
               this.strafingBackwards = true;
            }

            this.attacker.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
            this.attacker.lookAt(target, 30.0F, 30.0F);
         } else {
            this.attacker.getLookControl().setLookAt(target, 30.0F, 30.0F);
         }

         this.attackTime--;
         if (this.attackTime == 5 && canSeeTarget && !this.windupPlayed) {
            this.playWindupCue();
            this.windupPlayed = true;
         }

         if (this.attackTime == 0) {
            if (!canSeeTarget) {
               this.windupPlayed = false;
               return;
            }

            this.throwKunai(target);
            this.attackTime = this.attackIntervalMin;
            this.windupPlayed = false;
         } else if (this.attackTime < 0) {
            this.attackTime = this.attackIntervalMin;
            this.windupPlayed = false;
         }
      }
   }

   private void playWindupCue() {
      if (this.attacker.level() instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(
            ParticleRegistry.POSTURE_SPARK, this.attacker.getX(), this.attacker.getEyeY() - 0.2, this.attacker.getZ(), 6, 0.15, 0.15, 0.15, 0.05
         );
      }

      this.attacker
         .level()
         .playSound(
            null,
            this.attacker.getX(),
            this.attacker.getY(),
            this.attacker.getZ(),
            SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM,
            this.attacker.getSoundSource(),
            4.0F,
            1.4F
         );
   }

   private void throwKunai(LivingEntity target) {
      Item kunaiItem = (Item)BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("sengoku", "kunai"));
      if (kunaiItem != null) {
         ItemStack kunaiStack = new ItemStack(kunaiItem);
         KunaiEntity kunai = new KunaiEntity(this.attacker.level(), this.attacker, kunaiStack);
         double deltaX = target.getX() - this.attacker.getX();
         double deltaY = target.getY(0.3333333333333333) - kunai.getY();
         double deltaZ = target.getZ() - this.attacker.getZ();
         double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         float velocity = 2.5F;
         kunai.shoot(deltaX, deltaY + horizontalDistance * 0.2F, deltaZ, velocity, 1.0F);
         kunai.setBaseDamage(3.0);
         this.attacker.level().addFreshEntity(kunai);
         this.attacker
            .level()
            .playSound(
               null,
               this.attacker.getX(),
               this.attacker.getY(),
               this.attacker.getZ(),
               SoundEvents.PLAYER_ATTACK_SWEEP,
               this.attacker.getSoundSource(),
               1.0F,
               1.0F
            );
      }
   }
}
