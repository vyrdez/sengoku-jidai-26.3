package com.shioh.sengoku.entity;

import com.shioh.sengoku.registry.SoundRegistry;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class UmiInuEntity extends Monster {
   public UmiInuEntity(EntityType<? extends UmiInuEntity> type, Level level) {
      super(type, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 45, 10, 0.28F, 0.08F, true);
      this.lookControl = new SmoothSwimmingLookControl(this, 4);
      this.setPersistenceRequired();
   }

   protected SoundEvent getAmbientSound() {
      return SoundRegistry.UMI_INU_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.UMI_INU_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.UMI_INU_DEATH;
   }

   protected PathNavigation createNavigation(Level level) {
      return new WaterBoundPathNavigation(this, level);
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.ATTACK_DAMAGE, 5.0)
         .add(Attributes.FOLLOW_RANGE, 30.0)
         .add(Attributes.MOVEMENT_SPEED, 0.4)
         .add(Attributes.ARMOR, 2.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
   }

   public static boolean checkUmiInuSpawnRules(EntityType<UmiInuEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      try {
         if (!level.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
         }

         if (!level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return false;
         }

         int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
         if (blockLight > 7) {
            return false;
         }
      } catch (Throwable var6) {
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new UmiInuEntity.WanderGoal.FearDolphinGoal(this));
      this.goalSelector.addGoal(0, new UmiInuEntity.DetectPlayerGoal(this));
      this.goalSelector.addGoal(1, new UmiInuEntity.PursueGoal(this, 0.8));
      this.goalSelector.addGoal(2, new UmiInuEntity.WanderGoal(this));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
   }

   public void aiStep() {
      super.aiStep();
      if (this.isInWater()) {
         this.setAirSupply(300);
      }

      if (this.isInWater()) {
         Vec3 vel = this.getDeltaMovement();
         double horiz = vel.x * vel.x + vel.z * vel.z;
         if (horiz > 1.0E-6) {
            float desiredYaw = (float)(Mth.atan2(vel.z, vel.x) * 180.0 / Math.PI) - 90.0F;
            float yawDiff = Mth.wrapDegrees(desiredYaw - this.getYRot());
            float newYaw = this.getYRot() + Mth.clamp(yawDiff, -6.0F, 6.0F);
            this.setYRot(newYaw);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
         }
      }
   }

   static class DetectPlayerGoal extends Goal {
      private final UmiInuEntity umiInu;
      private int cooldown = 0;
      private static final double DETECT_RANGE = 48.0;

      public DetectPlayerGoal(UmiInuEntity umiInu) {
         this.umiInu = umiInu;
         this.setFlags(EnumSet.noneOf(Flag.class));
      }

      public boolean canUse() {
         if (this.cooldown-- > 0) {
            return false;
         }

         this.cooldown = 20;
         AABB box = new AABB(
            this.umiInu.getX() - 48.0,
            this.umiInu.getY() - 24.0,
            this.umiInu.getZ() - 48.0,
            this.umiInu.getX() + 48.0,
            this.umiInu.getY() + 24.0,
            this.umiInu.getZ() + 48.0
         );
         List<Player> candidates = this.umiInu
            .level()
            .getEntitiesOfClass(Player.class, box, px -> !px.isSpectator() && !px.isCreative() && (px.isInWater() || px.getVehicle() instanceof AbstractBoat));
         if (candidates.isEmpty()) {
            return false;
         }

         Player nearest = null;
         double bestDist = Double.MAX_VALUE;

         for (Player p : candidates) {
            double d = this.umiInu.distanceToSqr(p);
            if (d < bestDist) {
               bestDist = d;
               nearest = p;
            }
         }

         if (nearest == null) {
            return false;
         }

         this.umiInu.setTarget(nearest);
         return true;
      }

      public boolean canContinueToUse() {
         LivingEntity target = this.umiInu.getTarget();
         if (target != null && target.isAlive()) {
            if (target instanceof Player p && !p.isInWater() && !(p.getVehicle() instanceof AbstractBoat)) {
               this.umiInu.setTarget(null);
               return false;
            } else {
               return true;
            }
         } else {
            return false;
         }
      }

      public void stop() {
      }
   }

   static class PursueGoal extends Goal {
      private final UmiInuEntity umiInu;
      private final double speed;
      private int attackCooldown = 0;

      public PursueGoal(UmiInuEntity umiInu, double speed) {
         this.umiInu = umiInu;
         this.speed = speed;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity t = this.umiInu.getTarget();
         return t != null && t.isAlive();
      }

      public boolean canContinueToUse() {
         LivingEntity t = this.umiInu.getTarget();
         return t != null && t.isAlive();
      }

      public void start() {
         this.attackCooldown = 0;
      }

      public void stop() {
         this.umiInu.getNavigation().stop();
      }

      public void tick() {
         LivingEntity t = this.umiInu.getTarget();
         if (t != null) {
            if (this.attackCooldown > 0) {
               this.attackCooldown--;
            }

            if (this.umiInu.isInWater()) {
               double dx = t.getX() - this.umiInu.getX();
               double dy = t.getY() - this.umiInu.getY();
               double dz = t.getZ() - this.umiInu.getZ();
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (dist > 1.0E-6) {
                  double nx = dx / dist;
                  double ny = dy / dist;
                  double nz = dz / dist;
                  Vec3 vel = this.umiInu.getDeltaMovement();
                  double targetSpeed = 0.7;
                  double ax = (nx * targetSpeed - vel.x) * 0.24;
                  double ay = (ny * targetSpeed - vel.y) * 0.24;
                  double az = (nz * targetSpeed - vel.z) * 0.24;
                  this.umiInu.setDeltaMovement(vel.add(ax, ay, az));
               }

               if (!this.umiInu.getNavigation().isDone()) {
                  this.umiInu.getNavigation().stop();
               }
            } else {
               this.umiInu.getNavigation().moveTo(t, this.speed);
            }

            this.umiInu.getLookControl().setLookAt(t, 8.0F, 8.0F);
            this.umiInu.yBodyRot = this.umiInu.getYRot();
            if (this.umiInu.isWithinMeleeAttackRange(t) && this.attackCooldown <= 0) {
               this.attackCooldown = 20;
               if (!this.umiInu.level().isClientSide()) {
                  if (t instanceof Player p && (p.isCreative() || p.isSpectator())) {
                     return;
                  }

                  if (t instanceof Player p && p.getVehicle() instanceof AbstractBoat boat) {
                     try {
                        boat.hurt(this.umiInu.damageSources().mobAttack(this.umiInu), 2.0F);
                     } catch (Throwable var27) {
                     }
                  }

                  try {
                     this.umiInu.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
                  } catch (Throwable var26) {
                  }

                  float dmg = (float)this.umiInu.getAttributeValue(Attributes.ATTACK_DAMAGE);

                  try {
                     t.hurt(this.umiInu.damageSources().mobAttack(this.umiInu), dmg);
                  } catch (Throwable var25) {
                  }
               }
            }
         }
      }
   }

   static class WanderGoal extends Goal {
      private final UmiInuEntity umiInu;
      private Vec3 wanderTarget;
      private int wanderTime = 0;

      public WanderGoal(UmiInuEntity umiInu) {
         this.umiInu = umiInu;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (this.umiInu.getTarget() != null) {
            return false;
         }

         double angle = this.umiInu.random.nextDouble() * Math.PI * 2.0;
         double dist = 6.0 + this.umiInu.random.nextDouble() * 12.0;
         double tx = this.umiInu.getX() + Math.cos(angle) * dist;
         double tz = this.umiInu.getZ() + Math.sin(angle) * dist;
         double ty = this.umiInu.getY() + (this.umiInu.random.nextInt(5) - 2);
         BlockPos check = new BlockPos((int)tx, (int)ty, (int)tz);
         boolean inWater = false;

         for (int dy = -2; dy <= 2; dy++) {
            try {
               if (this.umiInu.level().getFluidState(check.offset(0, dy, 0)).is(FluidTags.WATER)) {
                  check = check.offset(0, dy, 0);
                  inWater = true;
                  break;
               }
            } catch (Throwable var15) {
            }
         }

         if (!inWater) {
            return false;
         }

         this.wanderTarget = new Vec3(check.getX() + 0.5, check.getY() + 0.5, check.getZ() + 0.5);
         this.wanderTime = 0;
         return true;
      }

      public boolean canContinueToUse() {
         if (this.umiInu.getTarget() != null) {
            return false;
         }

         if (this.wanderTarget == null) {
            return false;
         }

         double dx = this.wanderTarget.x - this.umiInu.getX();
         double dy = this.wanderTarget.y - this.umiInu.getY();
         double dz = this.wanderTarget.z - this.umiInu.getZ();
         return dx * dx + dy * dy + dz * dz > 1.0 && this.wanderTime < 200;
      }

      public void start() {
         this.wanderTime = 0;
      }

      public void stop() {
         this.wanderTarget = null;
         this.umiInu.getNavigation().stop();
      }

      public void tick() {
         if (this.wanderTarget != null) {
            this.wanderTime++;
            if (this.umiInu.isInWater()) {
               double dx = this.wanderTarget.x - this.umiInu.getX();
               double dy = this.wanderTarget.y - this.umiInu.getY();
               double dz = this.wanderTarget.z - this.umiInu.getZ();
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (dist > 1.0E-6) {
                  double nx = dx / dist;
                  double ny = dy / dist;
                  double nz = dz / dist;
                  Vec3 vel = this.umiInu.getDeltaMovement();
                  double ax = (nx * 0.3 - vel.x) * 0.08;
                  double ay = (ny * 0.3 - vel.y) * 0.08;
                  double az = (nz * 0.3 - vel.z) * 0.08;
                  this.umiInu.setDeltaMovement(vel.add(ax, ay, az));
               }

               this.umiInu.getLookControl().setLookAt(this.wanderTarget.x, this.wanderTarget.y, this.wanderTarget.z);
               if (!this.umiInu.getNavigation().isDone()) {
                  this.umiInu.getNavigation().stop();
               }
            }
         }
      }

      static class FearDolphinGoal extends Goal {
         private final UmiInuEntity umiInu;
         private LivingEntity nearestDolphin;
         private static final double FEAR_RANGE = 16.0;
         private static final double FLEE_SPEED = 0.9;

         public FearDolphinGoal(UmiInuEntity umiInu) {
            this.umiInu = umiInu;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
         }

         public boolean canUse() {
            List<Dolphin> dolphins = this.umiInu.level().getEntitiesOfClass(Dolphin.class, this.umiInu.getBoundingBox().inflate(16.0), d -> d.isAlive());
            if (dolphins.isEmpty()) {
               return false;
            }

            this.nearestDolphin = (LivingEntity)dolphins.get(0);
            return true;
         }

         public boolean canContinueToUse() {
            return this.nearestDolphin != null && this.nearestDolphin.isAlive() ? this.umiInu.distanceToSqr(this.nearestDolphin) < 512.0 : false;
         }

         public void stop() {
            this.nearestDolphin = null;
         }

         public void tick() {
            if (this.nearestDolphin != null) {
               double dx = this.umiInu.getX() - this.nearestDolphin.getX();
               double dy = this.umiInu.getY() - this.nearestDolphin.getY();
               double dz = this.umiInu.getZ() - this.nearestDolphin.getZ();
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (dist > 1.0E-6) {
                  double nx = dx / dist;
                  double ny = dy / dist;
                  double nz = dz / dist;
                  Vec3 vel = this.umiInu.getDeltaMovement();
                  double ax = (nx * 0.9 - vel.x) * 0.2;
                  double ay = (ny * 0.9 - vel.y) * 0.2;
                  double az = (nz * 0.9 - vel.z) * 0.2;
                  this.umiInu.setDeltaMovement(vel.add(ax, ay, az));
               }

               this.umiInu.setTarget(null);
            }
         }
      }
   }
}
