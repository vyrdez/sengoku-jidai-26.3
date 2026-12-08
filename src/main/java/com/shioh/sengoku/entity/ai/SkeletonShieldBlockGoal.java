package com.shioh.sengoku.entity.ai;

import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.Vec3;

public class SkeletonShieldBlockGoal extends Goal {
   private final Mob mob;
   private LivingEntity target;
   private static final double BLOCK_RANGE = 4.0;
   private static final int BLOCK_COOLDOWN = 6;
   private int blockCooldown = 0;
   private int blockDuration = 0;
   private static final int AFK_BREAK_THRESHOLD = 50;
   private static final int BASE_POSTURE_DAMAGE = 4;
   private static final float POSTURE_DAMAGE_MULTIPLIER = 1.1F;
   private static final Map<Mob, Long> DISABLED_BLOCKING_EXPIRY = new WeakHashMap<>();

   public SkeletonShieldBlockGoal(Mob mob) {
      this.mob = mob;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (!(this.mob instanceof Skeleton)) {
         return false;
      }

      if (this.mob.isPassenger()) {
         return false;
      }

      if (isBlockingDisabled(this.mob)) {
         return false;
      }

      if (WeaponBlockGoal.isPoiseBroken(this.mob)) {
         return false;
      }

      if (this.blockCooldown > 0) {
         this.blockCooldown--;
         return false;
      }

      if (!isHoldingShield(this.mob)) {
         return false;
      }

      LivingEntity target = this.mob.getTarget();
      if (target == null || !target.isAlive()) {
         return false;
      }

      if (!(target instanceof Villager) && !(target instanceof WanderingTrader)) {
         double distSq = this.mob.distanceToSqr(target);
         if (distSq > 16.0) {
            return false;
         }

         double dist = Math.sqrt(distSq);
         return dist < 1.4 ? false : this.mob.getRandom().nextFloat() < 0.6F;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.isPassenger()) {
         return false;
      } else if (this.target == null || !this.target.isAlive()) {
         return false;
      } else if (isBlockingDisabled(this.mob)) {
         return false;
      } else if (WeaponBlockGoal.isPoiseBroken(this.mob)) {
         return false;
      } else if (!isHoldingShield(this.mob)) {
         return false;
      } else {
         return !this.mob.isUsingItem() ? false : this.mob.distanceToSqr(this.target) <= 16.0;
      }
   }

   public void start() {
      this.target = this.mob.getTarget();
      this.blockDuration = 0;
      this.mob.startUsingItem(InteractionHand.OFF_HAND);
   }

   public void stop() {
      this.mob.stopUsingItem();
      this.target = null;
      this.blockCooldown = 6;
      this.blockDuration = 0;
   }

   public void tick() {
      if (this.target != null) {
         this.blockDuration++;
         this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
         double distSq = this.mob.distanceToSqr(this.target);
         if (distSq > 9.6) {
            try {
               this.mob.getNavigation().moveTo(this.target, 0.4);
            } catch (Throwable var4) {
            }
         }

         if (this.blockDuration > 50 && this.blockDuration % 20 == 0 && this.mob.getRandom().nextFloat() < 0.5F) {
            disableBlockingFor(this.mob, 6);
            if (this.target != null) {
               this.mob.setTarget(this.target);
            }
         }
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   private static boolean isHoldingShield(Mob mob) {
      ItemStack stack = mob.getOffhandItem();
      return !stack.isEmpty() && stack.getItem() instanceof ShieldItem;
   }

   public static boolean isCurrentlyBlocking(Mob mob) {
      if (mob == null || !(mob instanceof Skeleton)) {
         return false;
      }

      if (!mob.isUsingItem()) {
         return false;
      }

      if (isBlockingDisabled(mob)) {
         return false;
      }

      if (WeaponBlockGoal.isPoiseBroken(mob)) {
         return false;
      }

      if (!isHoldingShield(mob)) {
         return false;
      }

      LivingEntity target = mob.getTarget();
      return target != null && target.isAlive() ? mob.distanceToSqr(target) <= 16.0 : false;
   }

   public static boolean onSuccessfulShieldBlock(Mob mob, LivingEntity attacker, int fallbackPostureDamage) {
      if (mob == null) {
         return false;
      }

      playVanillaBlockSound(mob);
      spawnItemBlockParticles(mob);
      applyBlockPushback(mob, attacker);
      int scaledDamage = estimatePostureDamage(attacker, fallbackPostureDamage);
      boolean broke = WeaponBlockGoal.applyDirectPostureDamage(mob, scaledDamage, attacker);
      if (broke) {
         disableBlockingFor(mob, 100);
      }

      return broke;
   }

   private static void applyBlockPushback(Mob mob, LivingEntity attacker) {
      if (attacker != null && mob.level() != null && !mob.level().isClientSide()) {
         try {
            Vec3 dir = mob.position().subtract(attacker.position());
            if (dir.lengthSqr() < 1.0E-4) {
               return;
            }

            dir = dir.normalize();
            mob.setDeltaMovement(mob.getDeltaMovement().add(dir.x * 0.18, 0.02, dir.z * 0.18));
            mob.syncVelocity = true;
         } catch (Throwable var3) {
         }
      }
   }

   private static int estimatePostureDamage(LivingEntity attacker, int fallback) {
      if (attacker == null) {
         return fallback;
      }

      try {
         double atk = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
         int est = Math.max(1, (int)Math.round(atk * 1.1F));
         return Math.max(fallback, est);
      } catch (Throwable ignored) {
         return fallback;
      }
   }

   private static void playVanillaBlockSound(Mob mob) {
      if (mob.level() instanceof ServerLevel serverLevel) {
         serverLevel.playSound(null, mob.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1.0F, 1.0F);
      }
   }

   private static void spawnItemBlockParticles(Mob mob) {
      if (mob.level() instanceof ServerLevel serverLevel) {
         try {
            ItemStack shield = mob.getOffhandItem();
            if (shield.isEmpty()) {
               return;
            }

            serverLevel.sendParticles(
               new ItemParticleOption(ParticleTypes.ITEM, shield.getItem()), mob.getX(), mob.getY() + mob.getEyeHeight() * 0.6, mob.getZ(), 14, 0.3, 0.3, 0.3, 0.12
            );
         } catch (Throwable var4) {
         }

         try {
            serverLevel.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + mob.getEyeHeight() * 0.6, mob.getZ(), 10, 0.3, 0.3, 0.3, 0.15);
         } catch (Throwable var3) {
         }
      }
   }

   private static void disableBlockingFor(Mob mob, int ticks) {
      if (mob != null && ticks > 0) {
         try {
            if (mob.level() != null) {
               DISABLED_BLOCKING_EXPIRY.put(mob, mob.level().getGameTime() + ticks);
               mob.stopUsingItem();
            }
         } catch (Throwable var3) {
         }
      }
   }

   private static boolean isBlockingDisabled(Mob mob) {
      Long expiry = DISABLED_BLOCKING_EXPIRY.get(mob);
      if (expiry == null) {
         return false;
      }

      try {
         long now = mob.level() != null ? mob.level().getGameTime() : 0L;
         if (now > expiry) {
            DISABLED_BLOCKING_EXPIRY.remove(mob);
            return false;
         } else {
            return true;
         }
      } catch (Throwable ignored) {
         return true;
      }
   }
}
