package com.shioh.sengoku.entity;

import com.shioh.sengoku.sengokuFabric;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AkugyoEntity extends Monster {
   private int guardSearchCooldown = 0;
   private boolean returningToCenter = false;
   private static final int HEAL_INTERVAL_TICKS = 40;
   private static final float HEAL_AMOUNT = 1.0F;
   private int healTimer = 0;
   private static final int FIRE_BREATH_DURATION = 20;
   private static final int FIRE_BREATH_COOLDOWN_TICKS = 100;
   private static final double FIRE_BREATH_Y_OFFSET = 0.6;
   private int fireBreathTicks = 0;
   private int fireBreathCooldown = 0;

   public AkugyoEntity(EntityType<? extends AkugyoEntity> type, Level level) {
      super(type, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 45, 10, 0.28F, 0.08F, true);
      this.lookControl = new SmoothSwimmingLookControl(this, 4);
      this.setPersistenceRequired();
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

   protected SoundEvent getFlopSound() {
      return SoundEvents.ELDER_GUARDIAN_AMBIENT;
   }

   private void findAndSetGuardCenter() {
      if (!this.level().isClientSide()) {
         if (this.level().dimension() != Level.END) {
            if (!this.hasHome()) {
               try {
                  if (this.level() instanceof ServerLevel server) {
                     Registry<Structure> structureRegistry = server.registryAccess().lookupOrThrow(Registries.STRUCTURE);
                     Structure stronghold = structureRegistry.getValue(Identifier.parse("minecraft:stronghold"));
                     if (stronghold != null) {
                        StructureManager sm = server.structureManager();
                        BlockPos origin = this.blockPosition();
                        int searchRadius = 200;

                        for (int dx = -searchRadius; dx <= searchRadius; dx += 16) {
                           for (int dz = -searchRadius; dz <= searchRadius; dz += 16) {
                              for (int dy = -8; dy <= 8; dy += 4) {
                                 BlockPos check = origin.offset(dx, dy, dz);

                                 try {
                                    StructureStart start = sm.getStructureAt(check, stronghold);
                                    if (start != null && start.isValid()) {
                                       int tentativeY = check.getY() + 3;
                                       int seaFloorY = tentativeY;

                                       try {
                                          int minY = Math.max(this.level().getMinY(), tentativeY - 80);

                                          for (int y = tentativeY; y >= minY; y--) {
                                             BlockPos p = new BlockPos(check.getX(), y, check.getZ());
                                             if (!this.level().getFluidState(p).is(FluidTags.WATER)) {
                                                seaFloorY = y;
                                                break;
                                             }
                                          }
                                       } catch (Throwable var20) {
                                       }

                                       int cy = Math.min(seaFloorY + 20, 50);
                                       BlockPos centerUp = new BlockPos(check.getX(), cy, check.getZ());
                                       this.setHomeTo(centerUp, 200);

                                       try {
                                          sengokuFabric.LOGGER
                                             .info("Akugyo [{}] attached guard center to stronghold at {} (sea-floor)", this.getUUID(), centerUp);
                                       } catch (Throwable var18) {
                                       }

                                       return;
                                    }
                                 } catch (Throwable var21) {
                                 }
                              }
                           }
                        }
                     }
                  }

                  TagKey<Block> tag = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "akugyo_guards"));
                  BlockPos origin = this.blockPosition();
                  int searchRadius = 200;

                  for (int dx = -searchRadius; dx <= searchRadius; dx++) {
                     for (int dz = -searchRadius; dz <= searchRadius; dz++) {
                        for (int dy = -8; dy <= 8; dy++) {
                           BlockPos check = origin.offset(dx, dy, dz);
                           BlockState bs = this.level().getBlockState(check);
                           if (bs.is(tag)) {
                              int tentativeY = check.getY() + 3;
                              int seaFloorY = tentativeY;

                              try {
                                 int minY = Math.max(this.level().getMinY(), tentativeY - 80);

                                 for (int y = tentativeY; y >= minY; y--) {
                                    BlockPos p = new BlockPos(check.getX(), y, check.getZ());
                                    if (!this.level().getFluidState(p).is(FluidTags.WATER)) {
                                       seaFloorY = y;
                                       break;
                                    }
                                 }
                              } catch (Throwable var19) {
                              }

                              int cy = Math.min(seaFloorY + 20, 50);
                              BlockPos centerUp = new BlockPos(check.getX(), cy, check.getZ());
                              this.setHomeTo(centerUp, 200);

                              try {
                                 sengokuFabric.LOGGER.info("Akugyo [{}] attached guard center to tag block at {} (sea-floor)", this.getUUID(), centerUp);
                              } catch (Throwable var17) {
                              }

                              return;
                           }
                        }
                     }
                  }
               } catch (Throwable var22) {
               }
            }
         }
      }
   }

   public boolean isReturningToCenter() {
      return this.returningToCenter;
   }

   private void performFireBreathAttack(LivingEntity target) {
      this.getLookControl().setLookAt(target, 45.0F, 30.0F);
      Vec3 origin = this.position().add(0.0, this.getEyeHeight(), 0.0);
      Vec3 targetPos = target.getEyePosition(1.0F);
      Vec3 direction = targetPos.subtract(origin);
      if (!(direction.lengthSqr() < 1.0E-4)) {
         direction = direction.normalize();
         Vec3 breathEnd = origin.add(direction.scale(5.0));
         if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 1; i <= 10; i++) {
               Vec3 particlePos = origin.add(direction.scale(0.5 * i)).subtract(0.0, 0.6, 0.0);
               serverLevel.sendParticles(
                  ParticleTypes.FLAME, particlePos.x, particlePos.y, particlePos.z, 5, direction.x * 0.05, direction.y * 0.02, direction.z * 0.05, 0.0
               );
               serverLevel.sendParticles(
                  ParticleTypes.SMOKE, particlePos.x, particlePos.y, particlePos.z, 2, direction.x * 0.03, direction.y * 0.01, direction.z * 0.03, 0.0
               );
            }
         } else {
            for (int i = 1; i <= 10; i++) {
               Vec3 particlePos = origin.add(direction.scale(0.5 * i)).subtract(0.0, 0.6, 0.0);
               this.level()
                  .addParticle(ParticleTypes.FLAME, particlePos.x, particlePos.y, particlePos.z, direction.x * 0.02, direction.y * 0.01, direction.z * 0.02);
               this.level()
                  .addParticle(ParticleTypes.SMOKE, particlePos.x, particlePos.y, particlePos.z, direction.x * 0.01, direction.y * 0.005, direction.z * 0.01);
            }
         }

         if (!this.level().isClientSide() && this.fireBreathTicks % 4 == 0) {
            AABB breathZone = new AABB(origin, breathEnd).inflate(0.6);
            if (target.getBoundingBox().inflate(0.3).intersects(breathZone)) {
               target.hurt(this.damageSources().mobAttack(this), 4.5F);
               boolean blockedByPlayer = target instanceof Player p && p.isBlocking();
               if (!blockedByPlayer) {
                  target.setRemainingFireTicks(160);
               }
            }
         }
      }
   }

   protected PathNavigation createNavigation(Level level) {
      return new WaterBoundPathNavigation(this, level);
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 250.0)
         .add(Attributes.ATTACK_DAMAGE, 14.0)
         .add(Attributes.FOLLOW_RANGE, 128.0)
         .add(Attributes.MOVEMENT_SPEED, 2.4)
         .add(Attributes.ARMOR, 6.0)
         .add(Attributes.ARMOR_TOUGHNESS, 2.0)
         .add(Attributes.ATTACK_KNOCKBACK, 1.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.7);
   }

   public static boolean checkAkugyoSpawnRules(EntityType<AkugyoEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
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

         try {
            double h = 4.2;
            int need = Math.max(1, (int)Math.floor(h));
            boolean found = false;

            for (int down = 0; down >= -4; down--) {
               BlockPos base = pos.offset(0, down, 0);
               boolean ok = true;

               for (int i = 0; i < need; i++) {
                  BlockPos p = base.above(i);
                  if (!level.getFluidState(p).is(FluidTags.WATER)) {
                     ok = false;
                     break;
                  }
               }

               if (ok) {
                  found = true;
                  break;
               }
            }

            if (!found) {
               return false;
            }
         } catch (Throwable var14) {
         }
      } catch (Throwable var15) {
      }

      return Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new AkugyoEntity.SharkPursueGoal(this, 3.0));
      if (this.level() != null && this.level().dimension() == Level.END) {
         this.goalSelector.addGoal(4, new AkugyoEntity.FreeRoamGoal(this));
      } else {
         this.goalSelector.addGoal(4, new AkugyoEntity.GuardSwimGoal(this));
      }

      this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(0, new AkugyoEntity.DetectPlayerGoal(this));
   }

   public void aiStep() {
      super.aiStep();
      if (this.isInWater()) {
         this.setAirSupply(300);
         if (this.getTarget() == null && !this.returningToCenter) {
            BlockPos pos = this.blockPosition();
            double waterSurface = pos.getY();

            for (int y = pos.getY(); y <= pos.getY() + 12; y++) {
               BlockPos check = new BlockPos(pos.getX(), y, pos.getZ());
               if (!this.level().getFluidState(check).is(FluidTags.WATER)) {
                  waterSurface = y - 1.0;
                  break;
               }
            }

            double buoyancyTarget = waterSurface - 1.0;
            if (this.getY() < buoyancyTarget - 0.5) {
               Vec3 vel = this.getDeltaMovement();
               this.setDeltaMovement(vel.x, vel.y + 0.08, vel.z);
            }
         }
      }

      if (this.level().dimension() == Level.END) {
         if (this.returningToCenter) {
            this.returningToCenter = false;
         }

         if (this.hasHome()) {
            this.clearHome();
         }
      }

      if (!this.level().isClientSide() && this.level().dimension() != Level.END && this.guardSearchCooldown-- <= 0 && !this.hasHome()) {
         this.guardSearchCooldown = 200 + this.random.nextInt(200);
         this.findAndSetGuardCenter();
      }

      if (!this.level().isClientSide() && this.level().dimension() != Level.END) {
         for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0))) {
            try {
               p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 200, 2, false, true));
            } catch (Throwable var45) {
            }
         }
      }

      if (!this.level().isClientSide()
         && this.level().dimension() != Level.END
         && this.hasHome()
         && this.getTarget() == null
         && !this.returningToCenter
         && this.getHealth() < this.getMaxHealth()) {
         if (this.healTimer-- <= 0) {
            this.healTimer = 40;
            this.heal(1.0F);
         }
      } else {
         this.healTimer = 0;
      }

      if (this.isInWater()) {
         Vec3 vel = this.getDeltaMovement();
         double horiz = vel.x * vel.x + vel.z * vel.z;
         if (horiz > 1.0E-6) {
            float desiredYaw = (float)(Mth.atan2(vel.z, vel.x) * 180.0 / Math.PI) - 90.0F;
            float yawDiff = Mth.wrapDegrees(desiredYaw - this.getYRot());
            float maxTurn = 6.0F;
            float newYaw = this.getYRot() + Mth.clamp(yawDiff, -maxTurn, maxTurn);
            this.setYRot(newYaw);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
         }
      }

      if (this.level().dimension() != Level.END && this.hasHome()) {
         LivingEntity target = this.getTarget();
         double guardMax = 100.0;
         BlockPos center = this.getHomePosition();
         double cx = center.getX() + 0.5;
         double cy = center.getY() + 0.5;
         double cz = center.getZ() + 0.5;
         if (this.returningToCenter) {
            double rx = this.getX() - cx;
            double ry = this.getY() - cy;
            double rz = this.getZ() - cz;
            double rdistSq = rx * rx + ry * ry + rz * rz;
            if (!(rdistSq <= 16.0)) {
               if (!this.level().isClientSide()) {
                  double resumeNearStronghold = 100.0;
                  AABB box = new AABB(
                     cx - resumeNearStronghold, cy - 8.0, cz - resumeNearStronghold, cx + resumeNearStronghold, cy + 8.0, cz + resumeNearStronghold
                  );
                  Predicate<Player> resumePred = px -> !px.isSpectator() && !px.isCreative() && (px.isInWater() || px.getVehicle() instanceof AbstractBoat);
                  List<Player> players = this.level().getEntitiesOfClass(Player.class, box, resumePred::test);
                  if (!players.isEmpty()) {
                     Player p = players.get(0);
                     this.returningToCenter = false;
                     this.setTarget(p);

                     try {
                        sengokuFabric.LOGGER.info("Akugyo [{}] resumed pursuit of {} near guard center {}", new Object[]{this.getUUID(), p.getUUID(), center});
                     } catch (Throwable var42) {
                     }

                     return;
                  }
               }

               if (this.isInWater()) {
                  double dx = cx - this.getX();
                  double dy = cy - this.getY();
                  double dz = cz - this.getZ();
                  double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  if (dist > 1.0E-6) {
                     double nx = dx / dist;
                     double ny = dy / dist;
                     double nz = dz / dist;
                     Vec3 vel = this.getDeltaMovement();
                     double returnSpeed = this.level().dimension() == Level.END ? 2.0 : 1.2;
                     double ax = (nx * returnSpeed - vel.x) * 0.32;
                     double ay = (ny * returnSpeed - vel.y) * 0.32;
                     double az = (nz * returnSpeed - vel.z) * 0.32;
                     this.setDeltaMovement(vel.add(ax, ay, az));
                  }

                  this.getNavigation().stop();
               } else {
                  this.getNavigation().moveTo(cx, cy, cz, 6.0);
               }

               return;
            }

            this.returningToCenter = false;

            try {
               sengokuFabric.LOGGER.info("Akugyo [{}] returned to guard center {}", this.getUUID(), center);
            } catch (Throwable var44) {
            }
         }

         if (target != null) {
            double dx = target.getX() - cx;
            double dy = target.getY() - cy;
            double dz = target.getZ() - cz;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > guardMax * guardMax) {
               if (!this.level().isClientSide()) {
                  double strongholdCheckRadius = 100.0;
                  AABB strongBox = new AABB(
                     cx - strongholdCheckRadius, cy - 8.0, cz - strongholdCheckRadius, cx + strongholdCheckRadius, cy + 8.0, cz + strongholdCheckRadius
                  );
                  Predicate<Player> strongPred;
                  if (this.level().dimension() == Level.END) {
                     strongPred = px -> !px.isSpectator() && !px.isCreative() && (px.isInWater() || px.getVehicle() instanceof AbstractBoat);
                  } else {
                     strongPred = px -> !px.isSpectator();
                  }

                  List<Player> playersInBox = this.level().getEntitiesOfClass(Player.class, strongBox, strongPred::test);
                  if (!playersInBox.isEmpty()) {
                     Player p = playersInBox.get(0);
                     this.setTarget(p);
                     this.returningToCenter = false;
                     return;
                  }
               }

               this.setTarget(null);
               this.returningToCenter = true;

               try {
                  sengokuFabric.LOGGER.info("Akugyo [{}] abandoning target and returning to guard center {}", this.getUUID(), center);
               } catch (Throwable var43) {
               }

               return;
            }
         }
      }
   }

   static class DetectPlayerGoal extends Goal {
      private final AkugyoEntity akugyo;
      private int cooldown = 0;
      private static final double ALERT_RANGE = 128.0;
      private static final double PASSIVE_RANGE = 24.0;
      private static final double NEAR_STRONGHOLD_RANGE = 200.0;

      public DetectPlayerGoal(AkugyoEntity akugyo) {
         this.akugyo = akugyo;
         this.setFlags(EnumSet.noneOf(Flag.class));
      }

      public boolean canUse() {
         if (this.cooldown-- > 0) {
            return false;
         }

         this.cooldown = 20;
         if (this.akugyo.returningToCenter) {
            return false;
         }

         boolean inEnd = this.akugyo.level().dimension() == Level.END;
         double alertRange = inEnd ? 256.0 : 128.0;
         double passiveRange = inEnd ? 128.0 : 24.0;
         double vertical = inEnd ? 64.0 : 32.0;
         AABB searchBox = new AABB(
            this.akugyo.getX() - alertRange,
            this.akugyo.getY() - vertical,
            this.akugyo.getZ() - alertRange,
            this.akugyo.getX() + alertRange,
            this.akugyo.getY() + vertical,
            this.akugyo.getZ() + alertRange
         );
         Predicate<Player> candidatePred = px -> !px.isSpectator() && !px.isCreative() && (px.isInWater() || px.getVehicle() instanceof AbstractBoat);
         List<Player> candidates = this.akugyo.level().getEntitiesOfClass(Player.class, searchBox, candidatePred::test);
         if (candidates.isEmpty()) {
            return false;
         }

         Player p = null;
         double best = Double.MAX_VALUE;

         for (Player c : candidates) {
            double dx = c.getX() - this.akugyo.getX();
            double dy = c.getY() - this.akugyo.getY();
            double dz = c.getZ() - this.akugyo.getZ();
            double d2 = dx * dx + dy * dy + dz * dz;
            if (d2 < best) {
               best = d2;
               p = c;
            }
         }

         if (p == null) {
            return false;
         }

         double detectRange = passiveRange;
         if (this.akugyo.hasHome()) {
            BlockPos center = this.akugyo.getHomePosition();
            double dx = p.getX() - (center.getX() + 0.5);
            double dy = p.getY() - (center.getY() + 0.5);
            double dz = p.getZ() - (center.getZ() + 0.5);
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= 40000.0) {
               detectRange = alertRange;
            }
         }

         if (this.akugyo.distanceToSqr(p) <= detectRange * detectRange) {
            this.akugyo.setTarget(p);
            return true;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         LivingEntity t = this.akugyo.getTarget();
         if (t != null && t.isAlive() && !this.akugyo.returningToCenter) {
            if (t instanceof Player player && !player.isInWater() && !(player.getVehicle() instanceof AbstractBoat)) {
               this.akugyo.setTarget(null);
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

   static class FreeRoamGoal extends Goal {
      private final AkugyoEntity akugyo;
      private Vec3 roamTarget;
      private int roamTime = 0;
      private static final double ROAM_DISTANCE = 24.0;

      public FreeRoamGoal(AkugyoEntity akugyo) {
         this.akugyo = akugyo;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (this.akugyo.getTarget() != null) {
            return false;
         }

         if (this.akugyo.returningToCenter) {
            return false;
         }

         double angle = this.akugyo.random.nextDouble() * Math.PI * 2.0;
         double pitch = (this.akugyo.random.nextDouble() - 0.5) * Math.PI * 0.5;
         double dist = 8.0 + this.akugyo.random.nextDouble() * 24.0;
         double horizDist = Math.cos(pitch) * dist;
         double tx = this.akugyo.getX() + Math.cos(angle) * horizDist;
         double ty = this.akugyo.getY() + Math.sin(pitch) * dist;
         double tz = this.akugyo.getZ() + Math.sin(angle) * horizDist;
         this.roamTarget = new Vec3(tx, ty, tz);
         this.roamTime = 0;
         return true;
      }

      public boolean canContinueToUse() {
         if (this.akugyo.getTarget() != null) {
            return false;
         }

         if (this.akugyo.returningToCenter) {
            return false;
         }

         if (this.roamTarget == null) {
            return false;
         }

         double dx = this.roamTarget.x - this.akugyo.getX();
         double dy = this.roamTarget.y - this.akugyo.getY();
         double dz = this.roamTarget.z - this.akugyo.getZ();
         double d2 = dx * dx + dy * dy + dz * dz;
         return d2 > 4.0 && this.roamTime < 300;
      }

      public void start() {
         this.roamTime = 0;
      }

      public void stop() {
         this.roamTarget = null;
      }

      public void tick() {
         if (this.roamTarget != null) {
            this.roamTime++;
            if (this.akugyo.isInWater()) {
               double dx = this.roamTarget.x - this.akugyo.getX();
               double dy = this.roamTarget.y - this.akugyo.getY();
               double dz = this.roamTarget.z - this.akugyo.getZ();
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (dist > 1.0E-6) {
                  double nx = dx / dist;
                  double ny = dy / dist;
                  double nz = dz / dist;
                  Vec3 vel = this.akugyo.getDeltaMovement();
                  double targetSpeed = 0.35;
                  double accel = 0.07;
                  double ax = (nx * targetSpeed - vel.x) * accel;
                  double ay = (ny * targetSpeed - vel.y) * accel;
                  double az = (nz * targetSpeed - vel.z) * accel;
                  this.akugyo.setDeltaMovement(vel.add(ax, ay, az));
               }

               this.akugyo.getLookControl().setLookAt(this.roamTarget.x, this.roamTarget.y, this.roamTarget.z);
               if (!this.akugyo.getNavigation().isDone()) {
                  this.akugyo.getNavigation().stop();
               }
            }
         }
      }
   }

   static class GuardSwimGoal extends Goal {
      private final AkugyoEntity akugyo;
      private Vec3 wanderTarget;
      private int lookTime = 0;
      private static final double GUARD_SWIM_RADIUS = 12.0;

      public GuardSwimGoal(AkugyoEntity akugyo) {
         this.akugyo = akugyo;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (this.akugyo.level().dimension() == Level.END) {
            return false;
         }

         if (this.akugyo.returningToCenter) {
            return false;
         }

         if (this.akugyo.getTarget() != null) {
            return false;
         }

         if (!this.akugyo.hasHome()) {
            return false;
         }

         BlockPos center = this.akugyo.getHomePosition();
         double cx = center.getX() + 0.5;
         double cy = center.getY() + 0.5;
         double cz = center.getZ() + 0.5;
         double angle = this.akugyo.random.nextDouble() * Math.PI * 2.0;
         double dist = 3.0 + this.akugyo.random.nextDouble() * 9.0;
         double tx = cx + Math.cos(angle) * dist;
         double tz = cz + Math.sin(angle) * dist;
         double ty = cy + (this.akugyo.random.nextInt(7) - 3);
         BlockPos check = new BlockPos((int)Math.floor(tx), (int)Math.floor(ty), (int)Math.floor(tz));
         boolean found = false;

         for (int dy = -3; dy <= 3; dy++) {
            BlockPos p = check.offset(0, dy, 0);

            try {
               if (this.akugyo.level().getFluidState(p).is(FluidTags.WATER)) {
                  check = p;
                  found = true;
                  break;
               }
            } catch (Throwable var23) {
            }
         }

         if (!found) {
            return false;
         }

         this.wanderTarget = new Vec3(check.getX() + 0.5, check.getY() + 0.5, check.getZ() + 0.5);
         this.lookTime = 0;
         return true;
      }

      public boolean canContinueToUse() {
         if (this.akugyo.level().dimension() == Level.END) {
            return false;
         }

         if (this.akugyo.returningToCenter) {
            return false;
         }

         if (this.akugyo.getTarget() != null) {
            return false;
         }

         if (this.wanderTarget == null) {
            return false;
         }

         double dx = this.wanderTarget.x - this.akugyo.getX();
         double dy = this.wanderTarget.y - this.akugyo.getY();
         double dz = this.wanderTarget.z - this.akugyo.getZ();
         double d2 = dx * dx + dy * dy + dz * dz;
         return d2 > 1.0 && this.lookTime < 200;
      }

      public void start() {
         this.lookTime = 0;
         if (this.wanderTarget != null) {
            this.akugyo.getNavigation().moveTo(this.wanderTarget.x, this.wanderTarget.y, this.wanderTarget.z, 1.0);
         }
      }

      public void stop() {
         this.wanderTarget = null;
         this.akugyo.getNavigation().stop();
      }

      public void tick() {
         if (this.wanderTarget != null) {
            this.lookTime++;
            if (this.akugyo.isInWater()) {
               double dx = this.wanderTarget.x - this.akugyo.getX();
               double dy = this.wanderTarget.y - this.akugyo.getY();
               double dz = this.wanderTarget.z - this.akugyo.getZ();
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (dist > 1.0E-6) {
                  double nx = dx / dist;
                  double ny = dy / dist;
                  double nz = dz / dist;
                  Vec3 vel = this.akugyo.getDeltaMovement();
                  double targetSpeed = this.akugyo.level().dimension() == Level.END ? 1.5 : 0.6;
                  double ax = (nx * targetSpeed - vel.x) * 0.12;
                  double ay = (ny * targetSpeed - vel.y) * 0.12;
                  double az = (nz * targetSpeed - vel.z) * 0.12;
                  this.akugyo.setDeltaMovement(vel.add(ax, ay, az));
               }

               this.akugyo.getLookControl().setLookAt(this.wanderTarget.x, this.wanderTarget.y, this.wanderTarget.z);
            } else {
               this.akugyo.getNavigation().moveTo(this.wanderTarget.x, this.wanderTarget.y, this.wanderTarget.z, 1.0);
            }
         }
      }
   }

   static class SharkPursueGoal extends Goal {
      private final AkugyoEntity akugyo;
      private int attackCooldown = 0;
      private final double speed;
      private int circleTimer = 0;
      private float circleSide = 1.0F;
      private boolean ramming = false;
      private int ramTimer = 0;
      private Vec3 ramDirection = null;
      private static final int CIRCLE_DURATION = 80;
      private static final int RAM_DURATION = 40;

      public SharkPursueGoal(AkugyoEntity akugyo, double speed) {
         this.akugyo = akugyo;
         this.speed = speed;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity t = this.akugyo.getTarget();
         return this.akugyo.returningToCenter ? false : t != null && t.isAlive();
      }

      public boolean canContinueToUse() {
         LivingEntity t = this.akugyo.getTarget();
         return this.akugyo.returningToCenter ? false : t != null && t.isAlive();
      }

      public void start() {
         this.attackCooldown = 0;
         this.circleTimer = 0;
         this.ramming = false;
         this.ramTimer = 0;
         this.circleSide = this.akugyo.random.nextBoolean() ? 1.0F : -1.0F;
      }

      public void stop() {
         this.akugyo.getNavigation().stop();
      }

      public void tick() {
         LivingEntity t = this.akugyo.getTarget();
         if (t != null) {
            if (this.akugyo.returningToCenter) {
               this.akugyo.getNavigation().stop();
            } else {
               if (this.attackCooldown > 0) {
                  this.attackCooldown--;
               }

               if (this.akugyo.fireBreathCooldown > 0) {
                  this.akugyo.fireBreathCooldown--;
               }

               if (this.akugyo.isInWater()) {
                  double dx = t.getX() - this.akugyo.getX();
                  double dy = t.getY() - this.akugyo.getY();
                  double dz = t.getZ() - this.akugyo.getZ();
                  double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  Vec3 vel = this.akugyo.getDeltaMovement();
                  if (this.ramming) {
                     this.ramTimer++;
                     if (this.ramDirection != null) {
                        double targetSpeed = this.akugyo.level().dimension() == Level.END ? 1.85 : 1.35;
                        double ax = (this.ramDirection.x * targetSpeed - vel.x) * 0.14;
                        double ay = (this.ramDirection.y * targetSpeed - vel.y) * 0.14;
                        double az = (this.ramDirection.z * targetSpeed - vel.z) * 0.14;
                        this.akugyo.setDeltaMovement(vel.add(ax, ay, az));
                     }

                     if (this.ramTimer >= 40) {
                        this.ramming = false;
                        this.ramTimer = 0;
                        this.ramDirection = null;
                        this.circleTimer = 0;
                        this.circleSide = -this.circleSide;
                     }
                  } else {
                     this.circleTimer++;
                     if (this.circleTimer >= 80) {
                        if (this.akugyo.random.nextFloat() < 0.6F) {
                           this.ramming = true;
                           this.ramTimer = 0;
                           double rdx = t.getX() - this.akugyo.getX();
                           double rdy = t.getY() - this.akugyo.getY();
                           double rdz = t.getZ() - this.akugyo.getZ();
                           double rlen = Math.sqrt(rdx * rdx + rdy * rdy + rdz * rdz);
                           this.ramDirection = rlen > 1.0E-6 ? new Vec3(rdx / rlen, rdy / rlen, rdz / rlen) : new Vec3(0.0, 0.0, 1.0);
                        } else {
                           this.circleSide = -this.circleSide;
                           this.circleTimer = 0;
                        }
                     }

                     double orbitRadius = Math.min(dist * 1.2, 22.0);
                     double perpX = -dz * this.circleSide;
                     double perpZ = dx * this.circleSide;
                     double perpLen = Math.sqrt(perpX * perpX + perpZ * perpZ);
                     if (perpLen > 1.0E-6) {
                        perpX = perpX / perpLen * orbitRadius;
                        perpZ = perpZ / perpLen * orbitRadius;
                     }

                     double targetX = t.getX() + perpX - this.akugyo.getX();
                     double targetZ = t.getZ() + perpZ - this.akugyo.getZ();
                     double targetDist = Math.sqrt(targetX * targetX + dy * dy + targetZ * targetZ);
                     if (targetDist > 1.0E-6) {
                        double nx = targetX / targetDist;
                        double ny = dy / targetDist;
                        double nz = targetZ / targetDist;
                        double circleSpeed = this.akugyo.level().dimension() == Level.END ? 0.85 : 0.65;
                        double ax = (nx * circleSpeed - vel.x) * 0.7;
                        double ay = (ny * circleSpeed - vel.y) * 0.7;
                        double az = (nz * circleSpeed - vel.z) * 0.7;
                        this.akugyo.setDeltaMovement(vel.add(ax, ay, az));
                     }
                  }

                  if (!this.akugyo.getNavigation().isDone()) {
                     this.akugyo.getNavigation().stop();
                  }
               } else {
                  this.akugyo.getNavigation().moveTo(t, this.speed);
               }

               this.akugyo.getLookControl().setLookAt(t, 8.0F, 8.0F);
               this.akugyo.yBodyRot = this.akugyo.getYRot();
               double distSq = this.akugyo.distanceToSqr(t);
               double dist = Math.sqrt(distSq);
               boolean inFireBreathRange = dist >= 3.0 && dist <= 8.0;
               if (this.akugyo.fireBreathTicks > 0 && (dist < 2.5 || dist > 9.0)) {
                  this.akugyo.fireBreathTicks = 0;
                  this.akugyo.fireBreathCooldown = Math.max(this.akugyo.fireBreathCooldown, 20);
               }

               if (inFireBreathRange && this.akugyo.fireBreathTicks == 0 && this.akugyo.fireBreathCooldown <= 0) {
                  this.akugyo.fireBreathTicks = 20;
                  this.akugyo.playSound(SoundEvents.BLAZE_SHOOT, 1.2F, 0.8F + this.akugyo.getRandom().nextFloat() * 0.4F);
               }

               if (this.akugyo.fireBreathTicks > 0) {
                  this.akugyo.performFireBreathAttack(t);
                  this.akugyo.fireBreathTicks--;
                  if (this.akugyo.fireBreathTicks == 0) {
                     this.akugyo.fireBreathCooldown = 100;
                  }
               }

               if (this.akugyo.isWithinMeleeAttackRange(t)) {
                  if (this.attackCooldown <= 0) {
                     this.attackCooldown = 20;
                     if (this.akugyo.level() instanceof ServerLevel serverLevel && !(t instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                        if (t instanceof Player p && p.getVehicle() instanceof AbstractBoat boat) {
                           try {
                              boat.hurt(this.akugyo.damageSources().mobAttack(this.akugyo), 999.0F);
                           } catch (Throwable var47) {
                           }

                           if (!boat.isRemoved()) {
                              try {
                                 boat.discard();
                              } catch (Throwable var46) {
                              }
                           }
                        }

                        try {
                           this.akugyo.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
                        } catch (Throwable var45) {
                        }

                        float dmg = (float)this.akugyo.getAttributeValue(Attributes.ATTACK_DAMAGE);
                        if (this.akugyo.level().dimension() == Level.END) {
                           dmg *= 1.2F;
                        }

                        boolean hit = false;

                        try {
                           hit = t.hurtServer(serverLevel, this.akugyo.damageSources().mobAttack(this.akugyo), dmg);
                        } catch (Throwable ignored) {
                           try {
                              hit = this.akugyo.doHurtTarget(serverLevel, t);
                           } catch (Throwable ignored2) {
                              hit = false;
                           }
                        }

                        if (!hit) {
                           try {
                              DamageSource ds = this.akugyo.damageSources().mobAttack(this.akugyo);
                              boolean inv = false;

                              try {
                                 inv = t.isInvulnerableTo(serverLevel, ds);
                              } catch (Throwable var41) {
                              }

                              float hp = 0.0F;
                              float abs = 0.0F;

                              try {
                                 hp = t instanceof LivingEntity le ? le.getHealth() : 0.0F;
                              } catch (Throwable var40) {
                              }

                              try {
                                 abs = t instanceof LivingEntity le2 ? le2.getAbsorptionAmount() : 0.0F;
                              } catch (Throwable var39) {
                              }

                              sengokuFabric.LOGGER
                                 .warn(
                                    "Akugyo attack failed: akugyo={} target={} distSq={} attackDamage={} invulnerableToSource={} targetHP={} targetAbs={}",
                                    new Object[]{
                                       this.akugyo.getUUID(), t.getUUID(), distSq, this.akugyo.getAttributeValue(Attributes.ATTACK_DAMAGE), inv, hp, abs
                                    }
                                 );
                           } catch (Throwable var42) {
                           }
                        }
                     }
                  }
               } else if (this.attackCooldown > 0) {
                  this.attackCooldown--;
               }
            }
         }
      }
   }
}
