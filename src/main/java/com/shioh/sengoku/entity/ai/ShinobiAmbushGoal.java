package com.shioh.sengoku.entity.ai;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ShinobiAmbushGoal extends Goal {
   private static final Map<UUID, UUID> PLAYER_STALKER = new HashMap<>();
   private static final double DETECT_RANGE = 40.0;
   private static final double STALK_MIN = 10.0;
   private static final double STALK_MAX = 18.0;
   private static final double BACK_OFF_DIST = 8.0;
   private static final double PROXIMITY_TRIGGER = 3.5;
   private static final double SPOT_COS = 0.574;
   private static final int SHADOW_RECALC_INTERVAL = 40;
   private static final int POUNCE_DURATION = 30;
   private static final double STALK_SPEED = 0.58;
   private static final double POUNCE_SPEED = 1.6;
   private final Illusioner shinobi;
   private Player prey;
   private ShinobiAmbushGoal.Phase phase = ShinobiAmbushGoal.Phase.STALK;
   private int pounceTicks = 0;
   private int shadowRecalcTimer = 0;

   public ShinobiAmbushGoal(Illusioner shinobi) {
      this.shinobi = shinobi;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.shinobi.getTarget() != null) {
         return false;
      }

      this.prey = this.findPrey();
      if (this.prey == null) {
         return false;
      }

      UUID pid = this.prey.getUUID();
      UUID claimedBy = PLAYER_STALKER.get(pid);
      if (claimedBy != null && !claimedBy.equals(this.shinobi.getUUID())) {
         boolean stillActive = false;
         if (this.shinobi.level() instanceof net.minecraft.server.level.ServerLevel srvLevel) {
            net.minecraft.world.entity.Entity existing = srvLevel.getEntity(claimedBy);
            stillActive = existing instanceof Illusioner && !existing.isRemoved() && existing.isAlive();
         }
         if (stillActive) {
            return false;
         }

         PLAYER_STALKER.remove(pid);
      }

      PLAYER_STALKER.put(pid, this.shinobi.getUUID());
      return true;
   }

   public boolean canContinueToUse() {
      if (this.shinobi.getTarget() != null) {
         return false;
      } else if (this.prey == null || !this.prey.isAlive()) {
         return false;
      } else if (this.prey.isCreative() || this.prey.isSpectator()) {
         return false;
      } else {
         return this.phase == ShinobiAmbushGoal.Phase.POUNCE ? this.pounceTicks > 0 : true;
      }
   }

   public void start() {
      this.phase = ShinobiAmbushGoal.Phase.STALK;
      this.pounceTicks = 0;
      this.shadowRecalcTimer = 0;
      this.shinobi.setAggressive(false);
   }

   public void stop() {
      this.releaseClaim();
      this.prey = null;
      this.shinobi.getNavigation().stop();
      this.shinobi.setAggressive(false);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (this.prey != null) {
         this.shinobi.getLookControl().setLookAt(this.prey, 20.0F, this.shinobi.getMaxHeadXRot());
         if (this.phase == ShinobiAmbushGoal.Phase.STALK) {
            this.tickStalk();
         } else {
            this.tickPounce();
         }
      }
   }

   private void tickStalk() {
      double distSq = this.shinobi.distanceToSqr(this.prey);
      if (!this.isSpotted() && !(distSq < 12.25)) {
         double dist = Math.sqrt(distSq);
         if (dist > 18.0) {
            if (--this.shadowRecalcTimer <= 0) {
               this.shadowRecalcTimer = 40;
               Vec3 shadow = this.computeShadowPos(14.0);
               if (shadow != null) {
                  this.shinobi.getNavigation().moveTo(shadow.x, shadow.y, shadow.z, 0.58);
               }
            }
         } else if (dist < 8.0) {
            this.shadowRecalcTimer = 0;
            Vec3 retreat = this.computeShadowPos(12.0);
            if (retreat != null) {
               this.shinobi.getNavigation().moveTo(retreat.x, retreat.y, retreat.z, 0.46399999999999997);
            } else {
               Vec3 away = this.prey.position().subtract(this.shinobi.position()).normalize().scale(-10.0);
               this.shinobi
                  .getNavigation()
                  .moveTo(this.shinobi.getX() + away.x, this.shinobi.getY() + away.y, this.shinobi.getZ() + away.z, 0.46399999999999997);
            }
         } else {
            this.shinobi.getNavigation().stop();
            this.shadowRecalcTimer = 0;
         }
      } else {
         this.beginPounce();
      }
   }

   private void beginPounce() {
      this.phase = ShinobiAmbushGoal.Phase.POUNCE;
      this.pounceTicks = 30;
      this.shinobi.setAggressive(true);
      this.shinobi.setTarget(this.prey);
      Vec3 dir = this.prey.position().add(0.0, this.prey.getBbHeight() * 0.5, 0.0).subtract(this.shinobi.position()).normalize();
      this.shinobi.setDeltaMovement(dir.x * 0.75, 0.38, dir.z * 0.75);
      this.shinobi
         .level()
         .playSound(
            null,
            this.shinobi.getX(),
            this.shinobi.getY(),
            this.shinobi.getZ(),
            SoundEvents.VINDICATOR_CELEBRATE,
            this.shinobi.getSoundSource(),
            1.0F,
            0.85F + this.shinobi.getRandom().nextFloat() * 0.3F
         );
   }

   private void tickPounce() {
      if (this.pounceTicks > 0) {
         this.pounceTicks--;
         this.shinobi.getNavigation().moveTo(this.prey, 1.6);
      }
   }

   private boolean isSpotted() {
      Vec3 look = this.prey.getLookAngle();
      Vec3 toShinobi = new Vec3(this.shinobi.getX() - this.prey.getX(), this.shinobi.getEyeY() - this.prey.getEyeY(), this.shinobi.getZ() - this.prey.getZ())
         .normalize();
      double dot = look.dot(toShinobi);
      return dot < 0.574 ? false : this.shinobi.getSensing().hasLineOfSight(this.prey);
   }

   private Vec3 computeShadowPos(double dist) {
      double baseAngle = Math.toRadians(this.prey.getYRot() + 180.0);
      double spread = (this.shinobi.getRandom().nextDouble() - 0.5) * Math.toRadians(80.0);
      double angle = baseAngle + spread;
      double tx = this.prey.getX() + Math.cos(angle) * dist;
      double tz = this.prey.getZ() + Math.sin(angle) * dist;
      double ty = this.prey.getY();
      BlockPos bp = BlockPos.containing(tx, ty, tz);

      for (int dy = 0; dy >= -3; dy--) {
         BlockPos check = bp.offset(0, dy, 0);
         if (!this.shinobi.level().getBlockState(check).isAir() && this.shinobi.level().getBlockState(check.above()).isAir()) {
            ty = check.getY() + 1;
            break;
         }
      }

      return new Vec3(tx, ty, tz);
   }

   private Player findPrey() {
      return this.shinobi
         .level()
         .getNearestPlayer(
            this.shinobi.getX(), this.shinobi.getY(), this.shinobi.getZ(), 40.0, p -> p instanceof Player pl && !pl.isSpectator() && !pl.isCreative()
         );
   }

   private void releaseClaim() {
      if (this.prey != null) {
         UUID pid = this.prey.getUUID();
         UUID claimed = PLAYER_STALKER.get(pid);
         if (claimed != null && claimed.equals(this.shinobi.getUUID())) {
            PLAYER_STALKER.remove(pid);
         }
      }
   }

   private enum Phase {
      STALK,
      POUNCE;
   }
}
