package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.entity.EliteMob;
import com.shioh.sengoku.entity.GoryoEntity;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.SatomiSamuraiEntity;
import com.shioh.sengoku.entity.SengokuWindupPoseEntity;
import com.shioh.sengoku.entity.ShinobiLordEntity;
import com.shioh.sengoku.entity.TakedaSamuraiEntity;
import com.shioh.sengoku.entity.UmiNyoboEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.util.EntityVisibility;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AdvancedMeleeAttackGoal extends Goal {
   private final Mob mob;
   private final double speedModifier;
   private final boolean followingTargetEvenIfNotSeen;
   private AdvancedMeleeAttackGoal.Phase phase = AdvancedMeleeAttackGoal.Phase.GUARD;
   private static final double PREFERRED_MIN = 1.0;
   private static final double PREFERRED_MAX = 1.5;
   private static final double BREACH_DISTANCE = 1.8;
   private static final double HARD_MIN_DISTANCE = 0.6;
   private int windupRemaining = 0;
   private int windupTotal = 0;
   private static final int WINDUP_MIN = 1;
   private static final int WINDUP_MAX = 14;
   private static final int SWEEP_LEAD_TICKS = 6;
   private boolean feint = false;
   private static final float QUICK_ATTACK_CHANCE = 0.12F;
   private static final float FEINT_CHANCE = 0.0F;
   private int retreatTicks = 0;
   private int recoveryTicks = 0;
   private int guardTicks = 0;
   private int pressureTicks = 0;
   private boolean sweepSoundPlayed = false;
   private int attackCooldown = 0;
   private int attackVoiceCooldown = 0;
   private int pathUpdateTimer = 0;
   private static final int PATH_UPDATE_INTERVAL = 10;
   private int chainCount = 0;
   private int comboFollowupLimit = 0;
   private int smokeBombCooldown = 0;
   private boolean openingSmokeBombPending = false;
   private static final int MAX_CHAIN = 3;
   private static final int GENERIC_COMBO_FOLLOWUPS_MIN = 1;
   private static final int GENERIC_COMBO_FOLLOWUPS_MAX = 4;
   private static final int GENERIC_CHAIN_WINDUP_MIN = 14;
   private static final int GENERIC_CHAIN_WINDUP_MAX = 20;
   private static final double MIN_STRIKE_REACH = 2.25;
   private static final double STRIKE_REACH_PADDING = 0.75;
   private static final int COOLDOWN_MIN = 5;
   private static final int COOLDOWN_MAX = 10;
   private static final int ATTACK_VOICE_COOLDOWN_MIN = 20;
   private static final int ATTACK_VOICE_COOLDOWN_MAX = 100;
   private static final int SAMURAI_COOLDOWN_MIN = 4;
   private static final int SAMURAI_COOLDOWN_MAX = 8;
   private static final int CLAN_SAMURAI_COOLDOWN_MIN = 3;
   private static final int CLAN_SAMURAI_COOLDOWN_MAX = 6;
   private static final int SHINOBI_LORD_COOLDOWN_MIN = 5;
   private static final int SHINOBI_LORD_COOLDOWN_MAX = 10;
   private static final int WARLORD_COOLDOWN_MIN = 2;
   private static final int WARLORD_COOLDOWN_MAX = 4;
   private static final int WARLORD_PHASE_TWO_COOLDOWN_MIN = 1;
   private static final int WARLORD_PHASE_TWO_COOLDOWN_MAX = 3;
   private static final int SAMURAI_QUICK_WINDUP_MIN = 4;
   private static final int SAMURAI_QUICK_WINDUP_MAX = 7;
   private static final int CLAN_SAMURAI_QUICK_WINDUP_MIN = 2;
   private static final int CLAN_SAMURAI_QUICK_WINDUP_MAX = 4;
   private static final int SHINOBI_LORD_QUICK_WINDUP_MIN = 2;
   private static final int SHINOBI_LORD_QUICK_WINDUP_MAX = 3;
   private static final int WARLORD_QUICK_WINDUP_MIN = 2;
   private static final int WARLORD_QUICK_WINDUP_MAX = 3;
   private static final int WARLORD_PHASE_TWO_QUICK_WINDUP_MIN = 1;
   private static final int WARLORD_PHASE_TWO_QUICK_WINDUP_MAX = 2;
   private static final int SAMURAI_WINDUP_MIN = 4;
   private static final int SAMURAI_WINDUP_MAX = 6;
   private static final int CLAN_SAMURAI_WINDUP_MIN = 3;
   private static final int CLAN_SAMURAI_WINDUP_MAX = 6;
   private static final int SHINOBI_LORD_WINDUP_MIN = 3;
   private static final int SHINOBI_LORD_WINDUP_MAX = 7;
   private static final int WARLORD_WINDUP_MIN = 3;
   private static final int WARLORD_WINDUP_MAX = 5;
   private static final int WARLORD_PHASE_TWO_WINDUP_MIN = 3;
   private static final int WARLORD_PHASE_TWO_WINDUP_MAX = 4;
   private static final int SAMURAI_CHAIN_WINDUP_MIN = 10;
   private static final int SAMURAI_CHAIN_WINDUP_MAX = 16;
   private static final int CLAN_SAMURAI_CHAIN_WINDUP_MIN = 7;
   private static final int CLAN_SAMURAI_CHAIN_WINDUP_MAX = 11;
   private static final int SHINOBI_LORD_CHAIN_WINDUP_MIN = 8;
   private static final int SHINOBI_LORD_CHAIN_WINDUP_MAX = 12;
   private static final int WARLORD_CHAIN_WINDUP_MIN = 6;
   private static final int WARLORD_CHAIN_WINDUP_MAX = 9;
   private static final int WARLORD_PHASE_TWO_CHAIN_WINDUP_MIN = 4;
   private static final int WARLORD_PHASE_TWO_CHAIN_WINDUP_MAX = 7;
   private static final int SAMURAI_CHAIN_FOLLOWUPS_MIN = 1;
   private static final int SAMURAI_CHAIN_FOLLOWUPS_MAX = 2;
   private static final int CLAN_SAMURAI_CHAIN_FOLLOWUPS_MIN = 2;
   private static final int CLAN_SAMURAI_CHAIN_FOLLOWUPS_MAX = 3;
   private static final int SHINOBI_LORD_CHAIN_FOLLOWUPS_MIN = 2;
   private static final int SHINOBI_LORD_CHAIN_FOLLOWUPS_MAX = 2;
   private static final int WARLORD_CHAIN_FOLLOWUPS_MIN = 3;
   private static final int WARLORD_CHAIN_FOLLOWUPS_MAX = 5;
   private static final double WARLORD_FINISHER_KNOCKBACK_STRENGTH = 1.2;
   private static final double WARLORD_FINISHER_VERTICAL_BOOST = 0.18;
   private static final int SMOKE_BOMB_COOLDOWN_MIN = 90;
   private static final int SMOKE_BOMB_COOLDOWN_MAX = 150;
   private static final float SMOKE_BOMB_FOLLOWUP_CHANCE = 0.35F;
   private static final int SHINOBI_SMOKE_BOMB_COOLDOWN_MIN = 35;
   private static final int SHINOBI_SMOKE_BOMB_COOLDOWN_MAX = 70;
   private static final float SHINOBI_SMOKE_BOMB_FOLLOWUP_CHANCE = 0.7F;
   private static final double SMOKE_BOMB_MIN_DISTANCE = 6.0;
   private static final double SMOKE_BOMB_MAX_DISTANCE = 9.0;
   private static final double ALLY_SCAN_RADIUS = 5.0;
   private static final int MAX_SIMULTANEOUS_WINDUPS = 1;
   private static final Map<Mob, Boolean> ACTIVE_WINDUPS = new WeakHashMap<>();

   public AdvancedMeleeAttackGoal(Mob mob) {
      this(mob, 1.0, false);
   }

   public AdvancedMeleeAttackGoal(Mob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
      this.mob = mob;
      this.speedModifier = speedModifier;
      this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity target = this.mob.getTarget();
      if (target == null) {
         return false;
      } else if (WeaponBlockGoal.isPoiseBroken(this.mob) || WeaponBlockGoal.isStunned(this.mob)) {
         return false;
      } else if (this.mob.isPassenger()) {
         return false;
      } else {
         return this.isVanillaPreferredTarget(target) ? false : target.isAlive();
      }
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target == null || !target.isAlive()) {
         return false;
      } else if (WeaponBlockGoal.isPoiseBroken(this.mob) || WeaponBlockGoal.isStunned(this.mob)) {
         return false;
      } else if (this.mob.isPassenger()) {
         return false;
      } else {
         return this.isVanillaPreferredTarget(target) ? false : !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
      }
   }

   private boolean isVanillaPreferredTarget(LivingEntity target) {
      return target instanceof Villager || target instanceof WanderingTrader;
   }

   public void start() {
      this.phase = AdvancedMeleeAttackGoal.Phase.GUARD;
      this.guardTicks = this.initialGuardTicks();
      this.attackCooldown = 0;
      this.attackVoiceCooldown = 0;
      this.pathUpdateTimer = 0;
      this.chainCount = 0;
      this.comboFollowupLimit = 0;
      this.smokeBombCooldown = 0;
      this.openingSmokeBombPending = false;
      this.mob.setAggressive(false);
      this.mob.getNavigation().stop();
   }

   public void stop() {
      this.mob.setAggressive(false);
      ACTIVE_WINDUPS.remove(this.mob);
      this.windupRemaining = 0;
      this.sweepSoundPlayed = false;
      this.phase = AdvancedMeleeAttackGoal.Phase.GUARD;
      this.chainCount = 0;
      this.comboFollowupLimit = 0;
      this.openingSmokeBombPending = false;

      try {
         if (this.mob instanceof RoninEntity ronin) {
            ronin.setWindingUp(false);
            ronin.setWindupTicks(0);
         }

         if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
            windupPose.sengoku$setWindupPose(false);
         }
      } catch (Throwable var3) {
      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         if (WeaponBlockGoal.isPoiseBroken(this.mob) || WeaponBlockGoal.isStunned(this.mob)) {
            this.stop();
            this.mob.getNavigation().stop();
         } else if (this.mob.isPassenger()) {
            this.stop();
         } else {
            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dx = target.getX() - this.mob.getX();
            double dy = target.getY() - this.mob.getY();
            double dz = target.getZ() - this.mob.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (this.attackCooldown > 0) {
               this.attackCooldown--;
            }

            if (this.attackVoiceCooldown > 0) {
               this.attackVoiceCooldown--;
            }

            if (this.smokeBombCooldown > 0) {
               this.smokeBombCooldown--;
            }

            if (this.pathUpdateTimer > 0) {
               this.pathUpdateTimer--;
            }

            if (!(target instanceof Player)) {
               if (dist > 1.5) {
                  this.throttledMoveTo(target, 1.2 * this.speedModifier);
               } else {
                  this.mob.getNavigation().stop();
               }

               if (dist <= 1.5 && this.attackCooldown <= 0) {
                  try {
                     if (EntityVisibility.canDetect(this.mob, target)) {
                        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
                        this.mob.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
                        if (this.mob.level() instanceof ServerLevel serverLevel) { this.mob.doHurtTarget(serverLevel, target); }
                        this.playComboAttackVoice();
                     }
                  } catch (Throwable var11) {
                  }

                  this.attackCooldown = this.applyEasyCooldownScale(this.randomRange(5, 10));
               }
            } else {
               switch (this.phase) {
                  case GUARD:
                     this.handleGuard(target, dist);
                     break;
                  case PRESSURE:
                     this.handlePressure(target, dist);
                     break;
                  case WINDUP:
                     this.handleWindup(target, dist);
                     break;
                  case RETREAT:
                     this.handleRetreat(target, dist);
                     break;
                  case RECOVERY:
                     this.handleRecovery(target, dist);
               }
            }
         }
      }
   }

   private void handleGuard(LivingEntity target, double dist) {
      if (dist > 1.5) {
         this.throttledMoveTo(target, 1.2 * this.speedModifier);
      } else if (dist < 1.0) {
         this.backpedalFrom(target);
      } else {
         this.mob.getNavigation().stop();
         if (this.guardTicks > 0) {
            this.guardTicks--;
         } else if (this.nearbyWindups(target) >= 1) {
            this.guardTicks = this.delayedGuardTicks();
         } else {
            if (this.canStartWindup(dist)) {
               float r = this.mob.getRandom().nextFloat();
               float quickAttackChance = this.applyEasyAggressionScale(this.getQuickAttackChance());
               if (r < quickAttackChance) {
                  this.startQuickWindup();
               } else if (r < quickAttackChance + 0.0F) {
                  this.startFeint();
               } else {
                  this.startWindup();
               }
            } else {
               this.startPressure();
            }
         }
      }
   }

   private void handlePressure(LivingEntity target, double dist) {
      if (dist > 1.5) {
         this.throttledMoveTo(target, 1.2 * this.speedModifier);
      } else if (dist < 1.0) {
         this.backpedalFrom(target);
      } else {
         this.mob.getNavigation().stop();
      }

      if (this.pressureTicks > 0) {
         this.pressureTicks--;
      } else if (this.isEasyDifficulty() && this.mob.getRandom().nextFloat() < 0.35F) {
         this.pressureTicks = this.randomRange(6, 12);
      } else {
         if (this.canStartWindup(dist) && this.nearbyWindups(target) < 1) {
            float r = this.mob.getRandom().nextFloat();
            float quickAttackChance = this.applyEasyAggressionScale(this.getQuickAttackChance());
            if (r < quickAttackChance) {
               this.startQuickWindup();
            } else if (r < quickAttackChance + 0.0F) {
               this.startFeint();
            } else {
               this.startWindup();
            }
         } else {
            this.phase = AdvancedMeleeAttackGoal.Phase.GUARD;
            this.guardTicks = this.recoveryGuardTicks();
         }
      }
   }

   private void handleWindup(LivingEntity target, double dist) {
      if (!this.sweepSoundPlayed && this.windupRemaining <= 6) {
         this.playSweepTelegraph();
      }

      if (this.windupRemaining <= 0) {
         this.performStrike(target);
      } else {
         this.mob.setAggressive(true);

         try {
            if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
               windupPose.sengoku$setWindupPose(true);
            }
         } catch (Throwable var8) {
         }

         int halfway = this.windupTotal / 2;
         if (this.windupRemaining > halfway) {
            if (dist > 1.5) {
               this.throttledMoveTo(target, 0.8 * this.speedModifier);
            } else {
               this.mob.getNavigation().stop();
            }
         } else if (dist > 1.8) {
            this.throttledMoveTo(target, 1.0 * this.speedModifier);
         } else {
            this.mob.getNavigation().stop();
         }

         if (this.windupRemaining == halfway) {
            this.spawnParticle(ParticleTypes.CRIT, 1);
         }

         this.windupRemaining--;
         if (this.feint && this.windupRemaining <= 0) {
            this.feint = false;
            this.mob.setAggressive(false);
            ACTIVE_WINDUPS.remove(this.mob);
            this.phase = AdvancedMeleeAttackGoal.Phase.RETREAT;
            this.retreatTicks = this.randomRange(6, 10);

            try {
               if (this.mob instanceof RoninEntity ronin) {
                  ronin.setWindingUp(false);
                  ronin.setWindupTicks(0);
               }

               if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
                  windupPose.sengoku$setWindupPose(false);
               }
            } catch (Throwable var7) {
            }
         }
      }
   }

   private void startQuickWindup() {
      this.phase = AdvancedMeleeAttackGoal.Phase.WINDUP;
      this.feint = false;
      this.chainCount = 0;
      this.primeComboProfile();
      this.windupTotal = this.getQuickWindupTicks();
      this.windupRemaining = this.windupTotal;
      this.mob.setAggressive(true);
      ACTIVE_WINDUPS.put(this.mob, Boolean.TRUE);
      this.mob.getNavigation().stop();
      this.sweepSoundPlayed = false;
      this.playComboAttackVoice();

      try {
         if (this.mob instanceof RoninEntity ronin) {
            ronin.setWindingUp(true);
            ronin.setWindupTicks(this.windupTotal);
         }

         if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
            windupPose.sengoku$setWindupPose(true);
         }
      } catch (Throwable var4) {
      }

      try {
         WeaponBlockGoal.disableBlockingFor(this.mob, this.windupTotal + 2);
      } catch (Throwable var3) {
      }
   }

   private void startFeint() {
      this.phase = AdvancedMeleeAttackGoal.Phase.WINDUP;
      this.feint = true;
      this.chainCount = 0;
      this.comboFollowupLimit = 0;
      this.windupTotal = this.randomRange(3, 6);
      this.windupRemaining = this.windupTotal;
      this.mob.setAggressive(true);
      ACTIVE_WINDUPS.put(this.mob, Boolean.TRUE);
      this.mob.getNavigation().stop();
      this.playComboAttackVoice();
      this.playSweepTelegraph();
      this.spawnParticle(ParticleTypes.CRIT, 1);

      try {
         if (this.mob instanceof RoninEntity ronin) {
            ronin.setWindingUp(true);
            ronin.setWindupTicks(this.windupTotal);
         }

         if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
            windupPose.sengoku$setWindupPose(true);
         }
      } catch (Throwable var4) {
      }

      try {
         WeaponBlockGoal.disableBlockingFor(this.mob, this.windupTotal + 2);
      } catch (Throwable var3) {
      }
   }

   private void handleRetreat(LivingEntity target, double dist) {
      if (this.retreatTicks <= 0) {
         this.phase = AdvancedMeleeAttackGoal.Phase.RECOVERY;
         this.recoveryTicks = this.getRecoveryTicks();
      } else {
         this.retreatTicks--;
         if (dist < 1.5) {
            this.backpedalFrom(target);
         } else {
            this.mob.getNavigation().stop();
         }
      }
   }

   private void handleRecovery(LivingEntity target, double dist) {
      if (this.recoveryTicks <= 0) {
         this.phase = AdvancedMeleeAttackGoal.Phase.GUARD;
         this.guardTicks = this.recoveryGuardTicks();
      } else {
         this.recoveryTicks--;
         this.maintainSpacing(target, dist, true);
      }
   }

   private void maintainSpacing(LivingEntity target, double dist, boolean stopNavInside) {
      if (dist > 1.5) {
         this.throttledMoveTo(target, 0.9 * this.speedModifier);
      } else if (stopNavInside) {
         this.mob.getNavigation().stop();
      }
   }

   private void backpedalFrom(LivingEntity target) {
      if (this.pathUpdateTimer <= 0) {
         Vec3 away = this.mob.position().subtract(target.position());
         if (away.lengthSqr() < 1.0E-4) {
            away = new Vec3(this.mob.getRandom().nextDouble() - 0.5, 0.0, this.mob.getRandom().nextDouble() - 0.5);
         }

         Vec3 dest = this.mob.position().add(away.normalize().scale(2.0));
         this.mob.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.0 * this.speedModifier);
         this.pathUpdateTimer = 10;
      }
   }

   private void throttledMoveTo(LivingEntity target, double speed) {
      if (this.pathUpdateTimer <= 0) {
         this.mob.getNavigation().moveTo(target, speed);
         this.pathUpdateTimer = 10;
      }
   }

   private boolean canStartWindup(double dist) {
      return this.attackCooldown > 0 ? false : dist <= 1.5;
   }

   private void startWindup() {
      this.phase = AdvancedMeleeAttackGoal.Phase.WINDUP;
      this.chainCount = 0;
      this.primeComboProfile();
      this.windupTotal = this.getStandardWindupTicks();
      this.windupRemaining = this.windupTotal;
      this.mob.setAggressive(true);
      ACTIVE_WINDUPS.put(this.mob, Boolean.TRUE);
      this.mob.getNavigation().stop();
      this.pathUpdateTimer = 0;
      this.sweepSoundPlayed = false;
      this.playComboAttackVoice();

      try {
         if (this.mob instanceof RoninEntity ronin) {
            ronin.setWindingUp(true);
            ronin.setWindupTicks(this.windupTotal);
         }

         if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
            windupPose.sengoku$setWindupPose(true);
         }
      } catch (Throwable var4) {
      }

      try {
         WeaponBlockGoal.disableBlockingFor(this.mob, this.windupTotal + 3);
      } catch (Throwable var3) {
      }
   }

   private void performStrike(LivingEntity target) {
      this.mob.setAggressive(false);
      ACTIVE_WINDUPS.remove(this.mob);
      boolean landedHit = false;

      try {
         if (this.canLandStrike(target)) {
            if (this.mob.level() instanceof ServerLevel serverLevel) { this.mob.doHurtTarget(serverLevel, target); }
            landedHit = true;
         }
      } catch (Throwable var12) {
      }

      boolean continueCombo = landedHit && this.shouldContinueCombo();
      boolean warlordFinisher = landedHit && this.isWarlord() && !continueCombo;
      if (warlordFinisher) {
         this.applyWarlordFinisherKnockback(target);
         if (this.isPhaseTwoWarlord() && this.comboFollowupLimit > 0 && this.chainCount > 0 && this.mob instanceof WarlordEntity warlord) {
            warlord.playPhaseTwoFinisherSound();
         }
      }

      this.attackCooldown = this.applyEasyCooldownScale(this.randomRange(this.getAttackCooldownMin(), this.getAttackCooldownMax()));
      this.phase = AdvancedMeleeAttackGoal.Phase.RETREAT;
      this.retreatTicks = this.randomRange(10, 14);

      try {
         if (this.mob instanceof RoninEntity ronin) {
            ronin.setWindingUp(false);
            ronin.setWindupTicks(0);
         }

         if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
            windupPose.sengoku$setWindupPose(false);
         }
      } catch (Throwable var11) {
      }

      try {
         WeaponBlockGoal.disableBlockingFor(this.mob, 4);
      } catch (Throwable var10) {
      }

      if (landedHit && this.trySmokeBombReposition(target)) {
         this.chainCount = 0;
         this.phase = AdvancedMeleeAttackGoal.Phase.RECOVERY;
         this.recoveryTicks = this.randomRange(18, 28);
         this.mob.getNavigation().stop();
      } else {
         try {
            if (continueCombo) {
               this.chainCount++;
               this.phase = AdvancedMeleeAttackGoal.Phase.WINDUP;
               this.feint = false;
               this.sweepSoundPlayed = false;
               this.windupTotal = this.getChainWindupTicks();
               this.windupRemaining = this.windupTotal;
               this.mob.setAggressive(true);
               ACTIVE_WINDUPS.put(this.mob, Boolean.TRUE);
               this.mob.getNavigation().stop();
               this.playComboAttackVoice();

               try {
                  if (this.mob instanceof RoninEntity roninChain) {
                     roninChain.setWindingUp(true);
                     roninChain.setWindupTicks(this.windupTotal);
                  }

                  if (this.mob instanceof SengokuWindupPoseEntity windupPoseChain) {
                     windupPoseChain.sengoku$setWindupPose(true);
                  }
               } catch (Throwable var8) {
               }

               try {
                  WeaponBlockGoal.disableBlockingFor(this.mob, this.windupTotal + 2);
               } catch (Throwable var7) {
               }

               return;
            }
         } catch (Throwable var9) {
         }

         this.chainCount = 0;
         this.comboFollowupLimit = 0;
      }
   }

   private boolean canLandStrike(LivingEntity target) {
      if (!EntityVisibility.canDetect(this.mob, target)) {
         return false;
      }

      double strikeReach = Math.max(2.25, this.mob.getBbWidth() + target.getBbWidth() + 0.75);
      return this.mob.distanceToSqr(target) <= strikeReach * strikeReach ? true : this.mob.getBoundingBox().inflate(0.2).intersects(target.getBoundingBox());
   }

   private void startPressure() {
      this.phase = AdvancedMeleeAttackGoal.Phase.PRESSURE;
      this.pressureTicks = this.getPressureTicks();
      this.pathUpdateTimer = 0;
      this.mob.getNavigation().stop();
   }

   private boolean isPhaseTwoWarlord() {
      return this.mob instanceof WarlordEntity warlord && warlord.isPhaseTwo();
   }

   private boolean isShinobiLord() {
      return this.mob instanceof ShinobiLordEntity;
   }

   private boolean isUmiNyobo() {
      return this.mob instanceof UmiNyoboEntity;
   }

   private boolean isAggressiveSamurai() {
      return this.mob instanceof GoryoEntity
         || this.mob instanceof TakedaSamuraiEntity
         || this.mob instanceof SatomiSamuraiEntity
         || this.mob instanceof KobayakawaSamuraiEntity
         || this.mob instanceof Vindicator;
   }

   private boolean isRoninTier() {
      return this.mob instanceof RoninEntity;
   }

   private boolean isElite() {
      return this.mob instanceof EliteMob elite && elite.sengoku$isElite();
   }

   private boolean isEasyDifficulty() {
      return this.mob.level().getDifficulty() == Difficulty.EASY;
   }

   private int initialGuardTicks() {
      if (this.isElite()) {
         return this.randomRange(0, 2);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(1, 3);
      } else if (this.isWarlord()) {
         return this.randomRange(1, 4);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(1, 4);
      } else if (this.isShinobiLord()) {
         return this.randomRange(2, 5);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(1, 5);
      } else {
         return this.isRoninTier() ? this.randomRange(1, 3) : this.randomRange(5, 12);
      }
   }

   private int delayedGuardTicks() {
      if (this.isElite()) {
         return this.randomRange(1, 3);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(2, 5);
      } else if (this.isWarlord()) {
         return this.randomRange(2, 6);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(2, 5);
      } else if (this.isShinobiLord()) {
         return this.randomRange(2, 6);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(2, 6);
      } else {
         return this.isRoninTier() ? this.randomRange(2, 5) : this.randomRange(6, 14);
      }
   }

   private int recoveryGuardTicks() {
      if (this.isElite()) {
         return this.randomRange(2, 5);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(3, 6);
      } else if (this.isWarlord()) {
         return this.randomRange(3, 8);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(3, 7);
      } else if (this.isShinobiLord()) {
         return this.randomRange(4, 8);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(3, 8);
      } else {
         return this.isRoninTier() ? this.randomRange(3, 6) : this.randomRange(8, 20);
      }
   }

   private int getAttackCooldownMin() {
      if (this.isElite()) {
         return 1;
      } else if (this.isPhaseTwoWarlord()) {
         return 1;
      } else if (this.isWarlord()) {
         return 2;
      } else if (this.isUmiNyobo()) {
         return 3;
      } else if (this.isShinobiLord()) {
         return 5;
      } else if (this.isAggressiveSamurai()) {
         return 3;
      } else {
         return this.isRoninTier() ? 4 : 5;
      }
   }

   private int applyEasyCooldownScale(int ticks) {
      return this.isEasyDifficulty() ? Math.round(ticks * 1.6F) : ticks;
   }

   private int getAttackCooldownMax() {
      if (this.isElite()) {
         return 3;
      } else if (this.isPhaseTwoWarlord()) {
         return 3;
      } else if (this.isWarlord()) {
         return 4;
      } else if (this.isUmiNyobo()) {
         return 7;
      } else if (this.isShinobiLord()) {
         return 10;
      } else if (this.isAggressiveSamurai()) {
         return 6;
      } else {
         return this.isRoninTier() ? 8 : 10;
      }
   }

   private int getQuickWindupTicks() {
      if (this.isElite()) {
         return this.randomRange(1, 2);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(1, 2);
      } else if (this.isWarlord()) {
         return this.randomRange(2, 3);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(1, 3);
      } else if (this.isShinobiLord()) {
         return this.randomRange(2, 3);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(2, 4);
      } else {
         return this.isRoninTier() ? this.randomRange(4, 7) : this.randomRange(3, 5);
      }
   }

   private int getStandardWindupTicks() {
      if (this.isElite()) {
         return this.randomRange(1, 3);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(3, 4);
      } else if (this.isWarlord()) {
         return this.randomRange(3, 5);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(2, 6);
      } else if (this.isShinobiLord()) {
         return this.randomRange(3, 7);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(3, 6);
      } else {
         return this.isRoninTier() ? this.randomRange(4, 6) : this.randomRange(1, 14);
      }
   }

   private int getChainWindupTicks() {
      if (this.isElite()) {
         return this.randomRange(4, 7);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(4, 7);
      } else if (this.isWarlord()) {
         return this.randomRange(6, 9);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(6, 9);
      } else if (this.isShinobiLord()) {
         return this.randomRange(8, 12);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(7, 11);
      } else {
         return this.isRoninTier() ? this.randomRange(10, 16) : this.randomRange(14, 20);
      }
   }

   private int getPressureTicks() {
      if (this.isElite()) {
         return this.randomRange(4, 8);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(6, 10);
      } else if (this.isWarlord()) {
         return this.randomRange(8, 14);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(8, 16);
      } else if (this.isShinobiLord()) {
         return this.randomRange(10, 20);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(10, 18);
      } else {
         return this.isRoninTier() ? this.randomRange(10, 16) : this.randomRange(30, 55);
      }
   }

   private int getRecoveryTicks() {
      if (this.isElite()) {
         return this.randomRange(3, 6);
      } else if (this.isPhaseTwoWarlord()) {
         return this.randomRange(3, 7);
      } else if (this.isWarlord()) {
         return this.randomRange(6, 11);
      } else if (this.isUmiNyobo()) {
         return this.randomRange(10, 16);
      } else if (this.isShinobiLord()) {
         return this.randomRange(12, 20);
      } else if (this.isAggressiveSamurai()) {
         return this.randomRange(9, 16);
      } else {
         return this.isRoninTier() ? this.randomRange(10, 20) : this.randomRange(20, 35);
      }
   }

   private float getQuickAttackChance() {
      if (this.isElite()) {
         return 0.45F;
      } else if (this.isPhaseTwoWarlord()) {
         return 0.45F;
      } else if (this.isWarlord()) {
         return 0.32F;
      } else if (this.isUmiNyobo()) {
         return 0.25F;
      } else if (this.isShinobiLord()) {
         return 0.2F;
      } else if (this.isAggressiveSamurai()) {
         return 0.28F;
      } else {
         return this.isRoninTier() ? 0.2F : 0.12F;
      }
   }

   private float applyEasyAggressionScale(float chance) {
      return this.isEasyDifficulty() ? chance * 0.55F : chance;
   }

   private void primeComboProfile() {
      if (this.chainCount == 0) {
         if (this.isElite()) {
            this.comboFollowupLimit = this.randomRange(4, 6);
         } else if (this.isWarlord()) {
            this.comboFollowupLimit = this.randomRange(3, 5);
         } else if (this.isUmiNyobo()) {
            this.comboFollowupLimit = this.randomRange(3, 5);
         } else if (this.isShinobiLord()) {
            this.comboFollowupLimit = this.randomRange(2, 2);
         } else if (this.isAggressiveSamurai()) {
            this.comboFollowupLimit = this.randomRange(2, 3);
         } else if (this.isRoninTier()) {
            this.comboFollowupLimit = this.randomRange(1, 2);
         } else {
            this.comboFollowupLimit = Math.min(3, this.randomRange(1, 4));
         }
      }
   }

   private boolean shouldContinueCombo() {
      return this.comboFollowupLimit > 0 ? this.chainCount < this.comboFollowupLimit : false;
   }

   private boolean isWarlord() {
      return this.mob instanceof WarlordEntity;
   }

   private void applyWarlordFinisherKnockback(LivingEntity target) {
      if (target != null && !this.mob.level().isClientSide()) {
         Vec3 push = target.position().subtract(this.mob.position());
         double horizontalLengthSqr = push.x * push.x + push.z * push.z;
         if (horizontalLengthSqr < 1.0E-4) {
            push = new Vec3(this.mob.getRandom().nextDouble() - 0.5, 0.0, this.mob.getRandom().nextDouble() - 0.5);
            horizontalLengthSqr = push.x * push.x + push.z * push.z;
         }

         if (!(horizontalLengthSqr < 1.0E-4)) {
            Vec3 normalized = new Vec3(push.x, 0.0, push.z).normalize().scale(1.2);
            target.push(normalized.x, 0.18, normalized.z);
            target.syncVelocity = true;
         }
      }
   }

   private int nearbyWindups(LivingEntity target) {
      List<Mob> allies = this.mob.level().getEntitiesOfClass(Mob.class, this.mob.getBoundingBox().inflate(5.0));
      int count = 0;

      for (Mob other : allies) {
         if (other != this.mob) {
            LivingEntity ot = other.getTarget();
            if (ot == target && Boolean.TRUE.equals(ACTIVE_WINDUPS.get(other))) {
               count++;
            }
         }
      }

      return count;
   }

   private void spawnParticle(ParticleOptions type, int count) {
      if (this.mob.level() instanceof ServerLevel) {
         ServerLevel sl = (ServerLevel)this.mob.level();
         sl.sendParticles(type, this.mob.getX(), this.mob.getY() + this.mob.getEyeHeight() * 0.5, this.mob.getZ(), count, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private void playSweepTelegraph() {
      this.mob.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.15F);
      this.spawnParticle(ParticleTypes.SWEEP_ATTACK, 1);
      this.sweepSoundPlayed = true;

      try {
         if (this.mob instanceof SengokuWindupPoseEntity windupPose) {
            windupPose.sengoku$setWindupPose(true);
         }
      } catch (Throwable var3) {
      }
   }

   private void playComboAttackVoice() {
      if (this.attackVoiceCooldown <= 0) {
         if (!(this.mob instanceof WarlordEntity)) {
            SoundEvent attackSound = null;
            if (this.mob instanceof ShinobiLordEntity) {
               attackSound = SoundRegistry.SHINOBI_LORD_ATTACK;
            } else if (this.mob instanceof RoninEntity) {
               attackSound = SoundRegistry.RONIN_ATTACK;
            } else if (this.mob instanceof GoryoEntity) {
               attackSound = SoundRegistry.GORYO_ATTACK;
            } else if (!(this.mob instanceof TakedaSamuraiEntity)
               && !(this.mob instanceof SatomiSamuraiEntity)
               && !(this.mob instanceof KobayakawaSamuraiEntity)) {
               if (!(this.mob instanceof Vindicator)) {
                  return;
               }

               attackSound = SoundRegistry.SAMURAI_ATTACK;
            } else {
               attackSound = SoundRegistry.SAMURAI_ATTACK;
            }

            if (attackSound != SoundRegistry.RONIN_AMBIENT && attackSound != SoundRegistry.RONIN_AMBIENT_AGGRO) {
               if (attackSound != SoundRegistry.GORYO_AMBIENT && attackSound != SoundRegistry.GORYO_AMBIENT_AGGRO) {
                  this.mob.playSound(attackSound, 1.0F, 0.95F + this.mob.getRandom().nextFloat() * 0.15F);
                  this.attackVoiceCooldown = this.randomRange(20, 100);
               }
            }
         }
      }
   }

   private int randomRange(int min, int max) {
      return max <= min ? min : min + this.mob.getRandom().nextInt(max - min + 1);
   }

   private boolean trySmokeBombReposition(LivingEntity target) {
      if (target == null || !target.isAlive()) {
         return false;
      } else if (this.smokeBombCooldown > 0) {
         return false;
      } else if (!(this.mob instanceof ShinobiLordEntity)) {
         return false;
      } else {
         double distSqr = this.mob.distanceToSqr(target);
         float chance = distSqr <= 9.0 ? Math.min(0.9F, 0.85F) : 0.7F;
         if (this.mob.getRandom().nextFloat() > chance) {
            return false;
         } else if (this.teleportToSmokeBombPosition(target)) {
            this.smokeBombCooldown = this.randomRange(35, 70);
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean teleportToSmokeBombPosition(LivingEntity target) {
      if (this.mob.level() instanceof ServerLevel serverLevel) {
         double var28 = this.mob.getX() - target.getX();
         double offsetZ = this.mob.getZ() - target.getZ();
         double offsetLength = Math.sqrt(var28 * var28 + offsetZ * offsetZ);
         if (offsetLength < 0.001) {
            double fallbackAngle = this.mob.getRandom().nextDouble() * Math.PI * 2.0;
            var28 = Math.cos(fallbackAngle);
            offsetZ = Math.sin(fallbackAngle);
            offsetLength = 1.0;
         }

         var28 /= offsetLength;
         offsetZ /= offsetLength;

         for (int attempt = 0; attempt < 8; attempt++) {
            double angleOffset = (this.mob.getRandom().nextDouble() - 0.5) * (Math.PI * 4.0 / 5.0);
            double cos = Math.cos(angleOffset);
            double sin = Math.sin(angleOffset);
            double dirX = var28 * cos - offsetZ * sin;
            double dirZ = var28 * sin + offsetZ * cos;
            double distance = 6.0 + this.mob.getRandom().nextDouble() * 3.0;
            double candidateX = target.getX() + dirX * distance;
            double candidateZ = target.getZ() + dirZ * distance;
            double candidateY = target.getY() + 2.0;
            if (this.teleportToLocation(serverLevel, candidateX, candidateY, candidateZ)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean teleportToLocation(ServerLevel serverLevel, double x, double y, double z) {
      MutableBlockPos pos = new MutableBlockPos(x, y, z);

      while (pos.getY() > this.mob.level().getMinY() && !this.mob.level().getBlockState(pos).isSolid()) {
         pos.move(0, -1, 0);
      }

      BlockState blockState = this.mob.level().getBlockState(pos);
      if (!blockState.isSolid()) {
         return false;
      }

      double destinationX = x;
      double destinationY = pos.getY() + 1.0;
      double destinationZ = z;
      if (!this.mob
         .level()
         .noCollision(this.mob, this.mob.getBoundingBox().move(destinationX - this.mob.getX(), destinationY - this.mob.getY(), destinationZ - this.mob.getZ()))
         )
       {
         return false;
      }

      double previousX = this.mob.getX();
      double previousY = this.mob.getY();
      double previousZ = this.mob.getZ();
      this.mob.teleportTo(destinationX, destinationY, destinationZ);
      this.spawnSmokeBombParticles(serverLevel, previousX, previousY, previousZ);
      this.spawnSmokeBombParticles(serverLevel, this.mob.getX(), this.mob.getY(), this.mob.getZ());
      this.mob.playSound(SoundRegistry.SMOKE_BOMB, 1.0F, 0.95F + this.mob.getRandom().nextFloat() * 0.15F);
      return true;
   }

   private void spawnSmokeBombParticles(ServerLevel level, double x, double y, double z) {
      level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.6, z, 18, 0.45, 0.45, 0.45, 0.02);
      level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.2, z, 10, 0.3, 0.25, 0.3, 0.0);
      level.sendParticles(ParticleTypes.CLOUD, x, y + 0.2, z, 8, 0.25, 0.2, 0.25, 0.0);
   }

   private enum Phase {
      GUARD,
      PRESSURE,
      WINDUP,
      RETREAT,
      RECOVERY;
   }
}
