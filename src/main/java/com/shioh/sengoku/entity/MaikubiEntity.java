package com.shioh.sengoku.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MaikubiEntity extends Monster {
   private static final int SHOOT_COOLDOWN = 80;
   private int shootCooldown = 0;

   public MaikubiEntity(EntityType<? extends MaikubiEntity> type, Level level) {
      super(type, level);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.setNoGravity(true);
      this.xpReward = 10;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new MaikubiEntity.MaikubiAttackGoal(this));
      this.goalSelector.addGoal(2, new MaikubiEntity.MaikubiRandomFloatGoal(this));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.FLYING_SPEED, 0.25)
         .add(Attributes.ARMOR, 2.0);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITHER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.WITHER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.BLAZE_DEATH;
   }

   public void aiStep() {
      if (!this.level().isClientSide() && this.shootCooldown > 0) {
         this.shootCooldown--;
      }

      if (this.level().isClientSide()) {
         for (int i = 0; i < 2; i++) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
         }
      }

      super.aiStep();
   }


   @Override
   public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }

   private void performRangedAttack(LivingEntity target) {
      if (this.shootCooldown <= 0) {
         double dx = target.getX() - this.getX();
         double dy = target.getY(0.5) - this.getY(0.5);
         double dz = target.getZ() - this.getZ();
         double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
         double vx = dx / dist + this.getRandom().nextGaussian() * 0.05;
         double vy = dy / dist + this.getRandom().nextGaussian() * 0.05;
         double vz = dz / dist + this.getRandom().nextGaussian() * 0.05;
         Vec3 motion = new Vec3(vx, vy, vz);
         SmallFireball fireball = new SmallFireball(this.level(), this.getX(), this.getY(0.5), this.getZ(), motion);
         this.level().addFreshEntity(fireball);
         this.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 1.0F);
         this.shootCooldown = 80;
      }
   }

   protected PathNavigation createNavigation(Level level) {
      FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
      nav.setCanOpenDoors(false);
      nav.setCanFloat(true);
      return nav;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
   }

   static class MaikubiAttackGoal extends Goal {
      private final MaikubiEntity maikubi;
      private int attackTime = -1;

      public MaikubiAttackGoal(MaikubiEntity maikubi) {
         this.maikubi = maikubi;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = this.maikubi.getTarget();
         return target != null && target.isAlive() && this.maikubi.canAttack(target);
      }

      public void start() {
         this.attackTime = 0;
      }

      public void stop() {
         this.attackTime = -1;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         LivingEntity target = this.maikubi.getTarget();
         if (target != null) {
            double distanceSq = this.maikubi.distanceToSqr(target);
            boolean canSee = this.maikubi.getSensing().hasLineOfSight(target);
            this.maikubi.getLookControl().setLookAt(target, 10.0F, 10.0F);
            if (distanceSq > 256.0) {
               Vec3 targetPos = new Vec3(target.getX(), target.getY() + 3.0, target.getZ());
               this.maikubi.getMoveControl().setWantedPosition(targetPos.x, targetPos.y, targetPos.z, 1.0);
            } else if (distanceSq < 64.0) {
               Vec3 awayDir = this.maikubi.position().subtract(target.position()).normalize();
               Vec3 awayPos = this.maikubi.position().add(awayDir.scale(3.0));
               this.maikubi.getMoveControl().setWantedPosition(awayPos.x, awayPos.y + 2.0, awayPos.z, 1.0);
            }

            if (canSee && distanceSq < 400.0 && this.maikubi.shootCooldown <= 0) {
               this.maikubi.performRangedAttack(target);
            }
         }
      }
   }

   static class MaikubiMoveControl extends MoveControl {
      private final MaikubiEntity maikubi;
      private int floatDuration;

      public MaikubiMoveControl(MaikubiEntity maikubi) {
         super(maikubi);
         this.maikubi = maikubi;
      }

      public void tick() {
         if (this.operation == Operation.MOVE_TO && this.floatDuration-- <= 0) {
            this.floatDuration = this.floatDuration + this.maikubi.getRandom().nextInt(5) + 2;
            Vec3 vec3 = new Vec3(this.wantedX - this.maikubi.getX(), this.wantedY - this.maikubi.getY(), this.wantedZ - this.maikubi.getZ());
            double length = vec3.length();
            vec3 = vec3.normalize();
            if (this.canReach(vec3, Mth.ceil(length))) {
               this.maikubi.setDeltaMovement(this.maikubi.getDeltaMovement().add(vec3.scale(0.1)));
            } else {
               this.operation = Operation.WAIT;
            }
         }
      }

      private boolean canReach(Vec3 direction, int distance) {
         AABB aabb = this.maikubi.getBoundingBox();

         for (int i = 1; i < distance; i++) {
            aabb = aabb.move(direction);
            if (!this.maikubi.level().noCollision(this.maikubi, aabb)) {
               return false;
            }
         }

         return true;
      }
   }

   static class MaikubiRandomFloatGoal extends Goal {
      private final MaikubiEntity maikubi;

      public MaikubiRandomFloatGoal(MaikubiEntity maikubi) {
         this.maikubi = maikubi;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         MoveControl moveControl = this.maikubi.getMoveControl();
         if (!moveControl.hasWanted()) {
            return true;
         }

         double dx = moveControl.getWantedX() - this.maikubi.getX();
         double dy = moveControl.getWantedY() - this.maikubi.getY();
         double dz = moveControl.getWantedZ() - this.maikubi.getZ();
         double distSq = dx * dx + dy * dy + dz * dz;
         return distSq < 1.0 || distSq > 3600.0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void start() {
         RandomSource random = this.maikubi.getRandom();
         double x = this.maikubi.getX() + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
         double y = this.maikubi.getY() + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
         double z = this.maikubi.getZ() + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
         y = Mth.clamp(y, this.maikubi.level().getMinY() + 5, this.maikubi.level().getMaxY() - 5);
         this.maikubi.getMoveControl().setWantedPosition(x, y, z, 1.0);
      }
   }
}
