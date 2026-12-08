package com.shioh.sengoku.entity.ai;

import net.minecraft.world.InteractionHand;


import net.minecraft.server.level.ServerLevel;
import com.shioh.sengoku.entity.BanditEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.item.ItemStack;

public class BanditMeleeAttackGoal extends Goal {
   private final BanditEntity bandit;
   private final double speedModifier;
   private final boolean pauseWhenMobIdle;
   private int ticksUntilNextAttack;

   public BanditMeleeAttackGoal(BanditEntity bandit, double speedModifier, boolean pauseWhenMobIdle) {
      this.bandit = bandit;
      this.speedModifier = speedModifier;
      this.pauseWhenMobIdle = pauseWhenMobIdle;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity target = this.bandit.getTarget();
      return target != null && target.isAlive() ? this.hasValidMeleeWeapon() : false;
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.bandit.getTarget();
      return target != null && target.isAlive() ? this.hasValidMeleeWeapon() && (!this.pauseWhenMobIdle || !this.bandit.getNavigation().isDone()) : false;
   }

   private boolean hasValidMeleeWeapon() {
      ItemStack mainHand = this.bandit.getMainHandItem();
      ItemStack offHand = this.bandit.getOffhandItem();
      return this.bandit.isMeleeWeapon(mainHand) || this.bandit.isMeleeWeapon(offHand);
   }

   public void start() {
      this.bandit.setAggressive(true);
   }

   public void stop() {
      this.bandit.setAggressive(false);
      this.bandit.getNavigation().stop();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.bandit.getTarget();
      if (target != null) {
         double distance = this.bandit.distanceTo(target);
         boolean canSeeTarget = this.bandit.getSensing().hasLineOfSight(target);
         this.bandit.getLookControl().setLookAt(target, 30.0F, 30.0F);
         if (distance > 1.5) {
            this.bandit.getNavigation().moveTo(target, this.speedModifier);
         } else {
            this.bandit.getNavigation().stop();
         }

         this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
         if (distance <= 1.5 && canSeeTarget && this.ticksUntilNextAttack <= 0) {
            this.performAttack(target);
         }
      }
   }

   private void performAttack(LivingEntity target) {
      this.bandit.swing(this.bandit.getUsedItemHand() == null ? InteractionHand.MAIN_HAND : this.bandit.getUsedItemHand(), net.minecraft.world.item.component.SwingAnimation.DEFAULT);
      if (this.bandit.level() instanceof ServerLevel serverLevel) { this.bandit.doHurtTarget(serverLevel, target); }
      this.ticksUntilNextAttack = 20;
   }
}
