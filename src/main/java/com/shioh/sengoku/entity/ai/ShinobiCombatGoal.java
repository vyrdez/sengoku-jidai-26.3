package com.shioh.sengoku.entity.ai;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

public class ShinobiCombatGoal extends Goal {
   private static final double ENGAGE_MELEE_DIST = 5.0;
   private static final double DISENGAGE_DIST = 10.0;
   private static final int MODE_DURATION_MIN = 160;
   private static final int MODE_DURATION_MAX = 320;
   private final Mob shinobi;
   private final AdvancedMeleeAttackGoal meleeGoal;
   private final IllusionerKunaiAttackGoal kunaiGoal;
   private ShinobiCombatGoal.CombatMode currentMode = ShinobiCombatGoal.CombatMode.RANGED;
   private int modeSwitchTimer = 0;
   private static final int WEAKNESS_COOLDOWN_MIN = 400;
   private static final int WEAKNESS_COOLDOWN_MAX = 700;
   private static final float WEAKNESS_THROW_CHANCE = 0.015F;
   private static final double WEAKNESS_MIN_RANGE = 4.0;
   private static final double WEAKNESS_MAX_RANGE = 18.0;
   private static final int WEAKNESS_BASE_DURATION_TICKS = 400;
   private int weaknessCooldown = 0;
   private static final Set<UUID> FORCE_RANGED_ENTITIES = new HashSet<>();

   public static void requestRangedMode(Mob mob) {
      FORCE_RANGED_ENTITIES.add(mob.getUUID());
   }

   public ShinobiCombatGoal(Mob shinobi) {
      this.shinobi = shinobi;
      this.meleeGoal = new AdvancedMeleeAttackGoal(shinobi, 0.65, false);
      this.kunaiGoal = new IllusionerKunaiAttackGoal(shinobi, 0.55, 40, 20.0F);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      this.weaknessCooldown = this.randomWeaknessCooldown();
   }

   public boolean canUse() {
      LivingEntity target = this.shinobi.getTarget();
      return target != null && target.isAlive();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.shinobi.getTarget();
      return target != null && target.isAlive();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void start() {
      this.currentMode = this.chooseModeFromDistance();
      this.modeSwitchTimer = this.randomDuration();
      if (this.weaknessCooldown <= 0) {
         this.weaknessCooldown = this.randomWeaknessCooldown();
      }

      this.startSubGoal(this.currentMode);
   }

   public void stop() {
      this.stopSubGoal(this.currentMode);
   }

   public void tick() {
      LivingEntity target = this.shinobi.getTarget();
      if (target != null) {
         if (this.modeSwitchTimer > 0) {
            this.modeSwitchTimer--;
         }

         ShinobiCombatGoal.CombatMode desired = this.evaluateMode(target);
         if (desired != this.currentMode) {
            this.stopSubGoal(this.currentMode);
            this.currentMode = desired;
            this.modeSwitchTimer = this.randomDuration();
            this.startSubGoal(this.currentMode);
         }

         if (this.currentMode == ShinobiCombatGoal.CombatMode.MELEE) {
            this.meleeGoal.tick();
         } else {
            this.kunaiGoal.tick();
            this.tryThrowWeaknessPotion(target);
         }
      }
   }

   private void tryThrowWeaknessPotion(LivingEntity target) {
      if (this.weaknessCooldown > 0) {
         this.weaknessCooldown--;
      } else if (this.shinobi.level() instanceof ServerLevel serverLevel) {
         double distSq = this.shinobi.distanceToSqr(target);
         if (!(distSq < 16.0) && !(distSq > 324.0)) {
            if (!(this.shinobi.getRandom().nextFloat() > 0.015F)) {
               try {
                  ItemStack splashPotion = new ItemStack(Items.SPLASH_POTION);
                  splashPotion.set(
                     DataComponents.POTION_CONTENTS,
                     new PotionContents(Optional.empty(), Optional.empty(), List.of(new MobEffectInstance(MobEffects.WEAKNESS, 400, 0)), Optional.empty())
                  );
                  ThrownSplashPotion thrownPotion = new ThrownSplashPotion(this.shinobi.level(), this.shinobi, splashPotion);
                  thrownPotion.setPos(this.shinobi.getX(), this.shinobi.getEyeY() - 0.1, this.shinobi.getZ());
                  double dx = target.getX() - this.shinobi.getX();
                  double dy = target.getY(0.4) - thrownPotion.getY();
                  double dz = target.getZ() - this.shinobi.getZ();
                  thrownPotion.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 0.75F, 8.0F);
                  this.shinobi.level().addFreshEntity(thrownPotion);
                  this.shinobi.playSound(SoundEvents.WITCH_THROW, 1.0F, 0.9F + this.shinobi.getRandom().nextFloat() * 0.2F);
                  this.shinobi.swing(InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
               } catch (Throwable var13) {
               }

               this.weaknessCooldown = this.randomWeaknessCooldown();
            }
         }
      }
   }

   private int randomWeaknessCooldown() {
      return 400 + this.shinobi.getRandom().nextInt(301);
   }

   private ShinobiCombatGoal.CombatMode evaluateMode(LivingEntity target) {
      double distSq = this.shinobi.distanceToSqr(target);
      if (FORCE_RANGED_ENTITIES.remove(this.shinobi.getUUID())) {
         this.modeSwitchTimer = this.randomDuration();
         this.kunaiGoal.forceImmediateAttack();
         return ShinobiCombatGoal.CombatMode.RANGED;
      } else if (distSq < 25.0) {
         return ShinobiCombatGoal.CombatMode.MELEE;
      } else if (distSq > 100.0) {
         return ShinobiCombatGoal.CombatMode.RANGED;
      } else if (this.modeSwitchTimer <= 0) {
         return this.shinobi.getRandom().nextBoolean() ? ShinobiCombatGoal.CombatMode.MELEE : ShinobiCombatGoal.CombatMode.RANGED;
      } else {
         return this.currentMode;
      }
   }

   private ShinobiCombatGoal.CombatMode chooseModeFromDistance() {
      LivingEntity target = this.shinobi.getTarget();
      if (target == null) {
         return ShinobiCombatGoal.CombatMode.RANGED;
      }

      double distSq = this.shinobi.distanceToSqr(target);
      return distSq < 25.0 ? ShinobiCombatGoal.CombatMode.MELEE : ShinobiCombatGoal.CombatMode.RANGED;
   }

   private void startSubGoal(ShinobiCombatGoal.CombatMode mode) {
      if (mode == ShinobiCombatGoal.CombatMode.MELEE) {
         this.meleeGoal.start();
      } else {
         this.kunaiGoal.start();
      }
   }

   private void stopSubGoal(ShinobiCombatGoal.CombatMode mode) {
      if (mode == ShinobiCombatGoal.CombatMode.MELEE) {
         this.meleeGoal.stop();
      } else {
         this.kunaiGoal.stop();
      }
   }

   private int randomDuration() {
      return 160 + this.shinobi.getRandom().nextInt(161);
   }

   private enum CombatMode {
      MELEE,
      RANGED;
   }
}
