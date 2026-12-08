package com.shioh.sengoku.entity.ai;

import net.minecraft.server.level.ServerLevel;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;

public class YukiOnnaChargeAttackGoal extends Goal {
   private final YukiOnnaEntity yukiOnna;
   private int rechargeCooldown = 0;
   private int teleportTimer = 0;
   private int orbitTimer = 0;
   private Vec3 orbitOffset = Vec3.ZERO;

   public YukiOnnaChargeAttackGoal(YukiOnnaEntity yukiOnna) {
      this.yukiOnna = yukiOnna;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      LivingEntity target = this.yukiOnna.getTarget();
      return target != null && target.isAlive();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.yukiOnna.getTarget();
      return target != null && target.isAlive();
   }

   public void start() {
      LivingEntity target = this.yukiOnna.getTarget();
      if (target != null) {
         this.yukiOnna.setAggressive(true);
         this.pickNewOrbit(target);
      }

      this.rechargeCooldown = 0;
      this.teleportTimer = 100 + this.yukiOnna.getRandom().nextInt(100);
   }

   public void stop() {
      this.yukiOnna.setAggressive(false);
      this.rechargeCooldown = 20;
      this.orbitOffset = Vec3.ZERO;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.yukiOnna.getTarget();
      if (target != null) {
         if (--this.teleportTimer <= 0) {
            double distance = this.yukiOnna.distanceToSqr(target);
            if (distance > 100.0 || this.yukiOnna.getRandom().nextFloat() < 0.3F) {
               this.yukiOnna.teleportNearTarget(target);
               this.pickNewOrbit(target);
            }

            this.teleportTimer = 120 + this.yukiOnna.getRandom().nextInt(120);
         }

         if (--this.orbitTimer <= 0) {
            this.pickNewOrbit(target);
         }

         double distanceSq = this.yukiOnna.distanceToSqr(target);
         double speed = 1.6 + Math.min(distanceSq, 144.0) / 144.0 * 0.6;
         Vec3 targetPos = target.position();
         Vec3 wave = new Vec3(
            Math.sin((this.yukiOnna.tickCount + 20) * 0.35F) * 0.8,
            Math.sin((this.yukiOnna.tickCount + 5) * 0.25F) * 0.35,
            Math.cos((this.yukiOnna.tickCount + 20) * 0.35F) * 0.8
         );
         Vec3 moveTarget = targetPos.add(this.orbitOffset).add(wave);
         this.yukiOnna.getMoveControl().setWantedPosition(moveTarget.x, moveTarget.y + target.getEyeHeight() * 0.25, moveTarget.z, speed);
         this.yukiOnna.getLookControl().setLookAt(target, 30.0F, 30.0F);
         if (distanceSq < 6.25 && this.rechargeCooldown <= 0) {
            if (this.yukiOnna.level() instanceof ServerLevel serverLevel) { this.yukiOnna.doHurtTarget(serverLevel, target); }
            this.rechargeCooldown = 10;
         }

         if (this.rechargeCooldown > 0) {
            this.rechargeCooldown--;
         }
      }
   }

   private void pickNewOrbit(LivingEntity target) {
      Vec3 look = target.getViewVector(1.0F).normalize();
      Vec3 right = new Vec3(-look.z, 0.0, look.x).normalize();
      if (right.lengthSqr() < 1.0E-6) {
         right = new Vec3(1.0, 0.0, 0.0);
      }

      double radius = 1.5 + this.yukiOnna.getRandom().nextDouble() * 2.0;
      double side = (this.yukiOnna.getRandom().nextBoolean() ? 1 : -1) * radius;
      double behind = -1.2 - this.yukiOnna.getRandom().nextDouble() * 2.0;
      Vec3 lateral = right.scale(side);
      Vec3 backward = look.scale(behind);
      double vertical = 0.4 + this.yukiOnna.getRandom().nextDouble() * 1.2;
      this.orbitOffset = lateral.add(backward).add(0.0, vertical, 0.0);
      this.orbitTimer = 15 + this.yukiOnna.getRandom().nextInt(25);
   }
}
