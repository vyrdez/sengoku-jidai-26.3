package com.shioh.sengoku.entity;

import com.shioh.sengoku.registry.ParticleRegistry;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class UmiBozuEntity extends Monster {
   private int curseCooldown = 0;
   private static final int CURSE_COOLDOWN_TICKS = 300;
   private int beamDisruptTicks = 0;
   private static final int BEAM_DISRUPT_DURATION = 5;
   boolean offeringDistracted = false;

   public UmiBozuEntity(EntityType<? extends UmiBozuEntity> type, Level level) {
      super(type, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 45, 10, 0.28F, 0.08F, true);
      this.lookControl = new SmoothSwimmingLookControl(this, 4);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.ELDER_GUARDIAN_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.ELDER_GUARDIAN_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.ELDER_GUARDIAN_DEATH;
   }

   protected PathNavigation createNavigation(Level level) {
      return new WaterBoundPathNavigation(this, level);
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 300.0)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.MOVEMENT_SPEED, 0.58)
         .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 3.0)
         .add(Attributes.FOLLOW_RANGE, 128.0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new UmiBozuEntity.OfferingDistractGoal(this));
      this.goalSelector.addGoal(1, new UmiBozuEntity.DetectPlayerGoal(this));
      this.goalSelector.addGoal(2, new UmiBozuEntity.RiseToBossSurfaceGoal(this));
      this.goalSelector.addGoal(3, new UmiBozuEntity.SinkToFloorGoal(this));
      this.goalSelector.addGoal(3, new UmiBozuEntity.BeamBoatGoal(this));
      this.goalSelector.addGoal(4, new UmiBozuEntity.PursueAndAttackGoal(this));
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 128.0F, 1.0F));
   }

   public void aiStep() {
      super.aiStep();
      if (this.isInWater()) {
         this.setAirSupply(300);
      }
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      boolean result = super.hurtServer(serverLevel, source, amount);
      if (result && !this.level().isClientSide()) {
         this.beamDisruptTicks = 5;
         this.offeringDistracted = false;
         serverLevel.sendParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY(), this.getZ(), 20, 1.5, 1.0, 1.5, 0.1);
      }

      return result;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         if (this.beamDisruptTicks > 0) {
            this.beamDisruptTicks--;
         }

         if (this.curseCooldown > 0) {
            this.curseCooldown--;
         }

         LivingEntity target = this.getTarget();
         if (target != null && this.curseCooldown == 0 && !this.offeringDistracted) {
            if (target instanceof Player player) {
               player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 260, 1, false, true, true));
            }

            this.curseCooldown = 300;
         }
      } else {
         for (int b = 0; b < 4; b++) {
            double px = this.getX() + (this.random.nextDouble() - 0.5) * 3.0;
            double pz = this.getZ() + (this.random.nextDouble() - 0.5) * 3.0;
            double py = this.getY();

            for (int i = 0; i < 16; i++) {
               BlockPos check = BlockPos.containing(px, py + i, pz);
               if (!this.level().getFluidState(check).is(FluidTags.WATER)) {
                  py += i;
                  break;
               }
            }

            this.level().addParticle(ParticleRegistry.FOG_FLAT, px, py - 0.5, pz, 0.0, 0.1, 0.0);
            if (this.random.nextInt(3) == 0) {
               this.level().addParticle(ParticleTypes.SPLASH, px, py, pz, (this.random.nextDouble() - 0.5) * 0.5, 0.2, (this.random.nextDouble() - 0.5) * 0.5);
            }
         }
      }
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      boolean hit = super.doHurtTarget(serverLevel, target);
      if (hit && target instanceof LivingEntity living) {
         living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2));
      }

      return hit;
   }

   public static boolean checkUmiBozuSpawnRules(EntityType<UmiBozuEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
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
         if (blockLight > 4) {
            return false;
         }
      } catch (Throwable var6) {
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   static class BeamBoatGoal extends Goal {
      private final UmiBozuEntity mob;
      private AbstractBoat targetBoat = null;
      private int beamCooldown = 0;
      private static final int BEAM_RANGE = 32;

      public BeamBoatGoal(UmiBozuEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.noneOf(Flag.class));
      }

      public boolean canUse() {
         if (this.mob.level().isBrightOutside()) {
            return false;
         }

         if (this.mob.beamDisruptTicks > 0) {
            return false;
         }

         if (this.mob.offeringDistracted) {
            return false;
         }

         if (this.beamCooldown > 0) {
            this.beamCooldown--;
            return false;
         }

         AABB box = this.mob.getBoundingBox().inflate(32.0);
         List<AbstractBoat> boats = this.mob.level().getEntitiesOfClass(AbstractBoat.class, box, bx -> bx.getPassengers().stream().anyMatch(e -> e instanceof Player));
         if (boats.isEmpty()) {
            return false;
         }

         this.targetBoat = null;
         double best = Double.MAX_VALUE;

         for (AbstractBoat b : boats) {
            double d = this.mob.distanceToSqr(b);
            if (d < best) {
               best = d;
               this.targetBoat = b;
            }
         }

         return this.targetBoat != null;
      }

      public boolean canContinueToUse() {
         if (this.mob.level().isBrightOutside()) {
            return false;
         } else if (this.mob.beamDisruptTicks > 0) {
            return false;
         } else if (this.mob.offeringDistracted) {
            return false;
         } else if (this.targetBoat != null && this.targetBoat.isAlive()) {
            return this.mob.distanceTo(this.targetBoat) > 32.0F ? false : this.targetBoat.getPassengers().stream().anyMatch(e -> e instanceof Player);
         } else {
            return false;
         }
      }

      public void stop() {
         this.targetBoat = null;
         this.beamCooldown = 100;
      }

      public void tick() {
         if (this.targetBoat != null) {
            Vec3 start = this.mob.getEyePosition();
            Vec3 end = this.targetBoat.position().add(0.0, 0.5, 0.0);
            Vec3 dir = end.subtract(start);
            double length = dir.length();
            Vec3 step = dir.normalize().scale(0.5);
            int numParticles = (int)(length / 0.5);
            if (this.mob.level() instanceof ServerLevel serverLevel) {
               for (int i = 0; i < numParticles; i++) {
                  Vec3 pos = start.add(step.scale(i));
                  serverLevel.sendParticles(ParticleTypes.SOUL, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
                  if (i % 3 == 0) {
                     serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        pos.x,
                        pos.y,
                        pos.z,
                        1,
                        (this.mob.random.nextDouble() - 0.5) * 0.1,
                        0.02,
                        (this.mob.random.nextDouble() - 0.5) * 0.1,
                        0.0
                     );
                  }
               }
            }

            Vec3 boatVel = this.targetBoat.getDeltaMovement();
            this.targetBoat.setDeltaMovement(boatVel.x * 0.7, boatVel.y, boatVel.z * 0.7);
            this.targetBoat.syncVelocity = true;

            for (Entity passenger : this.targetBoat.getPassengers()) {
               if (passenger instanceof Player player) {
                  player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, false, false, true));
               }
            }
         }
      }
   }

   static class DetectPlayerGoal extends Goal {
      private final UmiBozuEntity mob;
      private int cooldown = 0;
      private static final double DETECT_RANGE = 128.0;

      public DetectPlayerGoal(UmiBozuEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.noneOf(Flag.class));
      }

      public boolean canUse() {
         if (this.mob.level().isBrightOutside()) {
            this.mob.setTarget(null);
            return false;
         }

         if (this.mob.offeringDistracted) {
            return false;
         }

         if (--this.cooldown > 0) {
            return false;
         }

         this.cooldown = 20;
         AABB box = new AABB(
            this.mob.getX() - 128.0, this.mob.getY() - 64.0, this.mob.getZ() - 128.0, this.mob.getX() + 128.0, this.mob.getY() + 64.0, this.mob.getZ() + 128.0
         );
         List<Player> candidates = this.mob.level().getEntitiesOfClass(Player.class, box, px -> !px.isSpectator() && !px.isCreative());
         if (candidates.isEmpty()) {
            return false;
         }

         Player nearest = null;
         double bestDist = Double.MAX_VALUE;

         for (Player p : candidates) {
            double d = this.mob.distanceToSqr(p);
            if (d < bestDist) {
               bestDist = d;
               nearest = p;
            }
         }

         if (nearest == null) {
            return false;
         }

         this.mob.setTarget(nearest);
         return true;
      }

      public boolean canContinueToUse() {
         if (this.mob.level().isBrightOutside()) {
            this.mob.setTarget(null);
            return false;
         }

         if (this.mob.offeringDistracted) {
            return false;
         }

         LivingEntity target = this.mob.getTarget();
         return target != null && target.isAlive();
      }

      public void stop() {
      }
   }

   static class OfferingDistractGoal extends Goal {
      private final UmiBozuEntity mob;
      private ItemEntity targetItem = null;
      private int distractedTicks = 0;
      private boolean distracted = false;
      private static final int DISTRACT_DURATION = 200;
      private static final double PICKUP_RANGE = 48.0;

      public OfferingDistractGoal(UmiBozuEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.noneOf(Flag.class));
      }

      public boolean canUse() {
         if (this.distracted && this.distractedTicks > 0 && this.mob.offeringDistracted) {
            return true;
         }

         AABB box = this.mob.getBoundingBox().inflate(48.0);
         List<ItemEntity> items = this.mob.level().getEntitiesOfClass(ItemEntity.class, box, itemx -> !itemx.isRemoved() && this.isOffering(itemx));
         if (items.isEmpty()) {
            return false;
         }

         this.targetItem = null;
         double best = Double.MAX_VALUE;

         for (ItemEntity item : items) {
            double d = this.mob.distanceToSqr(item);
            if (d < best) {
               best = d;
               this.targetItem = item;
            }
         }

         return this.targetItem != null;
      }

      public boolean canContinueToUse() {
         if (!this.mob.offeringDistracted) {
            return false;
         } else if (this.distracted && this.distractedTicks > 0) {
            return true;
         } else {
            return this.targetItem != null && !this.targetItem.isRemoved() ? this.mob.distanceTo(this.targetItem) < 48.0 : false;
         }
      }

      public void start() {
         this.distracted = false;
         this.distractedTicks = 0;
      }

      public void stop() {
         this.targetItem = null;
         this.distracted = false;
         this.distractedTicks = 0;
         this.mob.offeringDistracted = false;
      }

      public void tick() {
         if (this.distracted) {
            this.distractedTicks--;
            this.mob.setTarget(null);
            if (this.mob.level() instanceof ServerLevel serverLevel && this.mob.random.nextInt(3) == 0) {
               double angle = this.mob.random.nextDouble() * Math.PI * 2.0;
               double r = 1.5 + this.mob.random.nextDouble() * 2.0;
               serverLevel.sendParticles(
                  ParticleTypes.ENCHANTED_HIT,
                  this.mob.getX() + Math.cos(angle) * r,
                  this.mob.getY() + 1.0 + this.mob.random.nextDouble() * 2.0,
                  this.mob.getZ() + Math.sin(angle) * r,
                  1,
                  0.0,
                  0.02,
                  0.0,
                  0.01
               );
            }

            if (this.distractedTicks <= 0) {
               this.distracted = false;
               this.mob.offeringDistracted = false;
               this.targetItem = null;
            }
         } else if (this.targetItem != null && !this.targetItem.isRemoved()) {
            double dx = this.targetItem.getX() - this.mob.getX();
            double dy = this.targetItem.getY() - this.mob.getY();
            double dz = this.targetItem.getZ() - this.mob.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            this.mob.getLookControl().setLookAt(this.targetItem, 30.0F, 30.0F);
            this.mob.setTarget(null);
            if (dist > 1.5) {
               Vec3 vel = this.mob.getDeltaMovement();
               double speed = 0.55;
               double ax = (dx / dist * speed - vel.x) * 0.25;
               double ay = (dy / dist * speed - vel.y) * 0.1;
               double az = (dz / dist * speed - vel.z) * 0.25;
               this.mob.setDeltaMovement(vel.x + ax, vel.y + ay, vel.z + az);
            } else {
               this.mob.playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 2.0F, 0.4F);
               if (this.mob.level() instanceof ServerLevel serverLevel) {
                  serverLevel.sendParticles(
                     ParticleTypes.ENCHANTED_HIT, this.targetItem.getX(), this.targetItem.getY(), this.targetItem.getZ(), 30, 1.5, 1.0, 1.5, 0.15
                  );
               }

               AABB rewardBox = this.mob.getBoundingBox().inflate(64.0);

               for (Player p : this.mob.level().getEntitiesOfClass(Player.class, rewardBox, px -> !px.isSpectator())) {
                  if (p instanceof ServerPlayer sp) {
                     AdvancementHolder holder = sp.level().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("sengoku", "sea_offering"));
                     if (holder != null) {
                        sp.getAdvancements().award(holder, "distract_umibozu");
                     }
                  }
               }

               this.targetItem.discard();
               this.distracted = true;
               this.mob.offeringDistracted = true;
               this.distractedTicks = 200;
            }
         }
      }

      private boolean isOffering(ItemEntity item) {
         try {
            ItemStack stack = item.getItem();
            Holder<Item> holder = BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem());
            TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("sengoku", "umibozu_offering"));
            return holder.is(tag);
         } catch (Throwable ignored) {
            return false;
         }
      }
   }

   static class PursueAndAttackGoal extends Goal {
      private final UmiBozuEntity mob;
      private int attackCooldown = 0;
      private int windupTicks = 0;
      private static final int WINDUP_DURATION = 25;
      private boolean windingUp = false;
      private LivingEntity windupTarget = null;

      public PursueAndAttackGoal(UmiBozuEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (this.mob.level().isBrightOutside()) {
            return false;
         }

         if (this.mob.offeringDistracted) {
            return false;
         }

         LivingEntity target = this.mob.getTarget();
         return target != null && target.isAlive() && !this.mob.isUnderWater();
      }

      public boolean canContinueToUse() {
         if (this.mob.offeringDistracted) {
            return false;
         }

         LivingEntity target = this.mob.getTarget();
         return target != null && target.isAlive() && !this.mob.level().isBrightOutside();
      }

      public void start() {
         this.attackCooldown = 0;
         this.windingUp = false;
         this.windupTicks = 0;
      }

      public void stop() {
         this.mob.getNavigation().stop();
         this.windingUp = false;
         this.windupTicks = 0;
      }

      public void tick() {
         LivingEntity target = this.mob.getTarget();
         if (target != null) {
            if (this.attackCooldown > 0) {
               this.attackCooldown--;
            }

            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dx = target.getX() - this.mob.getX();
            double dz = target.getZ() - this.mob.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (!this.windingUp && dist > 1.0E-6) {
               double nx = dx / dist;
               double nz = dz / dist;
               Vec3 vel = this.mob.getDeltaMovement();
               double speed = 0.28;
               double ax = (nx * speed - vel.x) * 0.2;
               double az = (nz * speed - vel.z) * 0.2;
               this.mob.setDeltaMovement(vel.x + ax, vel.y, vel.z + az);
               float targetYaw = (float)(Math.atan2(nz, nx) * (180.0 / Math.PI)) - 90.0F;
               float currentYaw = this.mob.getYRot();
               float delta = Mth.wrapDegrees(targetYaw - currentYaw);
               float maxTurnPerTick = 12.0F;
               float newYaw = currentYaw + Mth.clamp(delta, -maxTurnPerTick, maxTurnPerTick);
               this.mob.setYRot(newYaw);
               this.mob.yBodyRot = newYaw;
            }

            if (!this.mob.level().isClientSide()) {
               if (dist < 5.0 && this.attackCooldown <= 0 && !this.windingUp) {
                  this.windingUp = true;
                  this.windupTicks = 0;
                  this.windupTarget = target;
                  this.mob.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.0F, 0.5F);
               }

               if (this.windingUp) {
                  this.windupTicks++;
                  if (this.mob.level() instanceof ServerLevel serverLevel) {
                     float progress = this.windupTicks / 25.0F;
                     int particleCount = (int)(2.0F + progress * 8.0F);
                     double spread = 0.5 + progress * 2.0;

                     for (int i = 0; i < particleCount; i++) {
                        double angle = this.mob.random.nextDouble() * Math.PI * 2.0;
                        double r = this.mob.random.nextDouble() * spread;
                        serverLevel.sendParticles(
                           ParticleTypes.ENCHANTED_HIT,
                           this.mob.getX() + Math.cos(angle) * r,
                           this.mob.getEyeY() - 0.5 + this.mob.random.nextDouble() * 1.5,
                           this.mob.getZ() + Math.sin(angle) * r,
                           1,
                           0.0,
                           0.05,
                           0.0,
                           0.02
                        );
                     }

                     if (this.windupTicks >= 25) {
                        serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), 3, 1.0, 0.5, 1.0, 0.0);
                        serverLevel.sendParticles(ParticleTypes.SOUL, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), 15, 2.0, 1.0, 2.0, 0.1);
                     }
                  }

                  if (this.windupTicks >= 25) {
                     this.windingUp = false;
                     this.windupTicks = 0;
                     if (this.windupTarget != null && this.windupTarget.isAlive()) {
                        if (this.windupTarget instanceof Player p && (p.isCreative() || p.isSpectator())) {
                           return;
                        }

                        try {
                           this.mob.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
                        } catch (Throwable var25) {
                        }

                        float dmg = (float)this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);

                        try {
                           this.windupTarget.hurt(this.mob.damageSources().mobAttack(this.mob), dmg);
                        } catch (Throwable var24) {
                        }

                        double kbDx = this.windupTarget.getX() - this.mob.getX();
                        double kbDz = this.windupTarget.getZ() - this.mob.getZ();
                        double kbDist = Math.sqrt(kbDx * kbDx + kbDz * kbDz);
                        if (kbDist > 1.0E-6) {
                           double nx = kbDx / kbDist;
                           double nz = kbDz / kbDist;
                           double kbStrength = 2.5;
                           this.windupTarget.setDeltaMovement(nx * kbStrength, 0.4, nz * kbStrength);
                           this.windupTarget.syncVelocity = true;
                           if (this.windupTarget instanceof Player p && p.getVehicle() instanceof AbstractBoat boat) {
                              boat.setDeltaMovement(nx * kbStrength, 0.4, nz * kbStrength);
                              boat.syncVelocity = true;
                           }
                        }
                     }

                     this.windupTarget = null;
                     this.attackCooldown = 60;
                  }
               }
            }
         }
      }
   }

   static class RiseToBossSurfaceGoal extends Goal {
      private final UmiBozuEntity mob;

      public RiseToBossSurfaceGoal(UmiBozuEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (this.mob.level().isBrightOutside()) {
            return false;
         } else if (this.mob.offeringDistracted) {
            return false;
         } else {
            return this.mob.getTarget() == null ? false : this.mob.isUnderWater();
         }
      }

      public boolean canContinueToUse() {
         return this.mob.getTarget() != null && this.mob.isUnderWater() && !this.mob.level().isBrightOutside() && !this.mob.offeringDistracted;
      }

      public void tick() {
         Vec3 motion = this.mob.getDeltaMovement();
         this.mob.setDeltaMovement(motion.x, Math.min(motion.y + 0.15, 0.8), motion.z);
      }
   }

   static class SinkToFloorGoal extends Goal {
      private final UmiBozuEntity mob;

      public SinkToFloorGoal(UmiBozuEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         return (this.mob.getTarget() == null || this.mob.level().isBrightOutside() || this.mob.offeringDistracted) && this.mob.isInWater();
      }

      public boolean canContinueToUse() {
         return (this.mob.getTarget() == null || this.mob.level().isBrightOutside() || this.mob.offeringDistracted) && this.mob.isInWater();
      }

      public void tick() {
         Vec3 motion = this.mob.getDeltaMovement();
         this.mob.setDeltaMovement(motion.x * 0.8, Math.max(motion.y - 0.04, -0.3), motion.z * 0.8);
      }
   }
}
