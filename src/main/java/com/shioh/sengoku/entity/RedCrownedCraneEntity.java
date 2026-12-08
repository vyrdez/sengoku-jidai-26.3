package com.shioh.sengoku.entity;

import com.shioh.sengoku.ai.CraneCautiousTemptGoal;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RedCrownedCraneEntity extends Animal {
   private static final Ingredient FOOD_ITEMS = Ingredient.of(new ItemLike[]{Items.COD, Items.SALMON});
   private int airborneTicks = 0;
   private boolean isInFlight = false;
   private Vec3 flightTarget = null;
   private int flightCooldown = 0;
   private int flightTicksActive = 0;
   private RedCrownedCraneEntity.FlightPhase flightPhase = RedCrownedCraneEntity.FlightPhase.GROUNDED;
   private int phaseTimer = 0;
   private double previousDistanceToTarget = Double.NaN;
   private int distanceIncreasingCounter = 0;
   private boolean playingDrinkAnimation = false;
   private boolean playingFeatherAnimation = false;
   private static final EntityDataAccessor<Boolean> DATA_DRINKING = SynchedEntityData.defineId(RedCrownedCraneEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_PREENING = SynchedEntityData.defineId(RedCrownedCraneEntity.class, EntityDataSerializers.BOOLEAN);
   private int drinkAnimationTimer = 0;
   private int preenAnimationTimer = 0;
   private int drinkCooldownTimer = 0;
   private int preenCooldownTimer = 0;
   private int stepHeightApplyTimer = 0;
   private int stepStuckCounter = 0;
   private boolean isResting = false;
   private int restTimer = 0;
   private Vec3 targetVelocity = Vec3.ZERO;
   private float moveAnimationFactor = 0.0F;
   private static final int HEAVY_TICK_INTERVAL = 4;
   private static final int VELOCITY_TICK_INTERVAL = 2;
   private boolean stepHeightSet = false;

   public boolean isResting() {
      return this.isResting;
   }

   protected PathNavigation createNavigation(Level level) {
      return new GroundPathNavigation(this, level);
   }

   public RedCrownedCraneEntity(EntityType<? extends Animal> type, Level world) {
      super(type, world);

      try {
         Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
         stepHeightField.setAccessible(true);
         stepHeightField.setFloat(this, 3.0F);
         this.stepHeightSet = true;
      } catch (Exception var4) {
      }
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 8.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.FLYING_SPEED, 0.3)
         .add(Attributes.STEP_HEIGHT, 3.0)
         .add(Attributes.TEMPT_RANGE, 10.0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      if (SengokuConfig.getInstance().cranesFleeEnabled) {
         this.goalSelector.addGoal(3, new CraneCautiousTemptGoal(this, 1.25));
      }

      this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0) {
         public boolean canUse() {
            return RedCrownedCraneEntity.this.isResting ? false : super.canUse();
         }
      });
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
   }

   public boolean isFood(ItemStack stack) {
      return FOOD_ITEMS.test(stack);
   }

   @Nullable
   public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      return (AgeableMob)ModEntities.RED_CROWNED_CRANE.create(level, EntitySpawnReason.BREEDING);
   }

   public void tick() {
      super.tick();
      if (!this.onGround()) {
         this.airborneTicks++;
      } else {
         this.airborneTicks = 0;
         if (this.flightPhase != RedCrownedCraneEntity.FlightPhase.GROUNDED && this.flightPhase != RedCrownedCraneEntity.FlightPhase.LANDING) {
            this.flightPhase = RedCrownedCraneEntity.FlightPhase.GROUNDED;
            this.isInFlight = false;
         }
      }

      if (!this.level().isClientSide()) {
         if (this.tickCount % 4 == 0) {
            this.handleFlightBehavior();
            if (this.restTimer > 0) {
               this.restTimer--;
               if (this.restTimer <= 0) {
                  this.isResting = false;

                  try {
                     this.getNavigation().stop();
                  } catch (Throwable var10) {
                  }
               }
            }

            this.updateIdleAnimations();
         } else if (this.restTimer > 0) {
            this.restTimer--;
            if (this.restTimer <= 0) {
               this.isResting = false;
            }
         }
      }

      if (!this.level().isClientSide() && this.isResting) {
         try {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.targetVelocity = Vec3.ZERO;
         } catch (Throwable var9) {
         }
      } else {
         if (this.tickCount % 2 == 0) {
            this.applyVelocitySmoothing();
         }

         double hvx = this.getDeltaMovement().x;
         double hvz = this.getDeltaMovement().z;
         double horizLen = Math.sqrt(hvx * hvx + hvz * hvz);
         double desired = Math.min(1.0, horizLen / 0.25);
         this.moveAnimationFactor = (float)this.lerp(this.moveAnimationFactor, desired, 0.25);
      }
   }

   private void maintainStepHeight() {
      if (this.stepHeightApplyTimer <= 0) {
         this.stepHeightApplyTimer = 40;
      } else {
         this.stepHeightApplyTimer--;
      }
   }

   private void handleFlightBehavior() {
      if (this.flightCooldown > 0) {
         this.flightCooldown--;
      }

      if (this.isInFlight && this.flightTarget != null) {
         this.flightTicksActive++;
         if (this.flightTicksActive > 100) {
            this.endFlight();
         } else {
            this.updateFlightMovement();
         }
      }

      if (this.onGround() && this.horizontalCollision && !this.isInFlight) {
         Vec3 motion = this.getDeltaMovement();
         this.setDeltaMovement(motion.x, 0.42, motion.z);
         double horiz = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
         if (horiz < 0.06) {
            this.stepStuckCounter++;
         } else {
            this.stepStuckCounter = 0;
         }

         if (this.stepStuckCounter > 2) {
            Vec3 look = this.getLookAngle();
            if (look == null || Math.abs(look.x) < 1.0E-6 && Math.abs(look.z) < 1.0E-6) {
               look = new Vec3(this.random.nextDouble() - 0.5, 0.0, this.random.nextDouble() - 0.5).normalize();
            }

            int ddx = (int)Math.signum(look.x);
            int ddz = (int)Math.signum(look.z);
            if (ddx == 0 && ddz == 0) {
               double yawRad = Math.toRadians(this.getYRot());
               ddx = (int)Math.signum(Math.cos(yawRad));
               ddz = (int)Math.signum(Math.sin(yawRad));
               if (ddx == 0 && ddz == 0) {
                  ddx = 1;
                  ddz = 0;
               }
            }

            BlockPos aheadPos = this.blockPosition().offset(ddx, 0, ddz);
            double nx = aheadPos.getX() + 0.5;
            double ny = aheadPos.getY() + 1.0;
            double nz = aheadPos.getZ() + 0.5;
            this.setDeltaMovement(look.x * 0.8, 1.0, look.z * 0.8);

            try {
               this.jumpFromGround();
            } catch (Throwable var15) {
            }

            this.isInFlight = false;
            this.flightPhase = RedCrownedCraneEntity.FlightPhase.GROUNDED;
            this.stepStuckCounter = 0;
         }
      }
   }

   private boolean isPlayerHoldingFood(Player player) {
      try {
         ItemStack mainHand = player.getMainHandItem();
         ItemStack offHand = player.getOffhandItem();
         return FOOD_ITEMS.test(mainHand) || FOOD_ITEMS.test(offHand);
      } catch (Throwable ignored) {
         return false;
      }
   }

   private void initiateTakeoff(Player fromPlayer) {
      Vec3 awayDirection = new Vec3(this.getX() - fromPlayer.getX(), 0.0, this.getZ() - fromPlayer.getZ()).normalize();
      if (awayDirection.equals(Vec3.ZERO)) {
         awayDirection = new Vec3(this.random.nextDouble() - 0.5, 0.0, this.random.nextDouble() - 0.5).normalize();
      }

      double targetX = this.getX() + awayDirection.x * 20.0 + (this.random.nextDouble() - 0.5) * 8.0;
      double targetZ = this.getZ() + awayDirection.z * 20.0 + (this.random.nextDouble() - 0.5) * 8.0;
      double targetY = this.clampFlightTargetY(this.getY() + 15.0 + this.random.nextDouble() * 10.0);
      this.flightTarget = new Vec3(targetX, targetY, targetZ);
      this.isInFlight = true;
      this.flightPhase = RedCrownedCraneEntity.FlightPhase.TAKEOFF;
      this.phaseTimer = 20;
      this.flightCooldown = 200;
      Vec3 currentMotion = this.getDeltaMovement();
      this.targetVelocity = new Vec3(awayDirection.x * 0.3, 0.5, awayDirection.z * 0.3);
      this.isResting = false;
      this.restTimer = 0;
      this.flightTicksActive = 0;
      this.previousDistanceToTarget = Double.NaN;
      this.distanceIncreasingCounter = 0;
   }

   public void fleeAwayFrom(Player fromPlayer) {
      Vec3 awayDirection = new Vec3(this.getX() - fromPlayer.getX(), 0.0, this.getZ() - fromPlayer.getZ());
      if (awayDirection.equals(Vec3.ZERO)) {
         awayDirection = new Vec3(this.random.nextDouble() - 0.5, 0.0, this.random.nextDouble() - 0.5).normalize();
      } else {
         awayDirection = awayDirection.normalize();
      }

      double horizDist = 8.0 + this.random.nextDouble() * 6.0;
      double targetX = this.getX() + awayDirection.x * horizDist + (this.random.nextDouble() - 0.5) * 3.0;
      double targetZ = this.getZ() + awayDirection.z * horizDist + (this.random.nextDouble() - 0.5) * 3.0;
      double targetY = this.clampFlightTargetY(this.getY() + 6.0 + this.random.nextDouble() * 4.0);
      this.flightTarget = new Vec3(targetX, targetY, targetZ);
      this.isInFlight = true;
      this.flightPhase = RedCrownedCraneEntity.FlightPhase.TAKEOFF;
      this.phaseTimer = 10;
      this.flightCooldown = 80;
      this.targetVelocity = new Vec3(awayDirection.x * 0.5, 0.6, awayDirection.z * 0.5);
      this.isResting = false;
      this.restTimer = 0;
      this.flightTicksActive = 0;
      this.previousDistanceToTarget = Double.NaN;
      this.distanceIncreasingCounter = 0;
   }

   public void fleeAwayFrom(Entity fromEntity) {
      Vec3 awayDirection = new Vec3(this.getX() - fromEntity.getX(), 0.0, this.getZ() - fromEntity.getZ());
      if (awayDirection.equals(Vec3.ZERO)) {
         awayDirection = new Vec3(this.random.nextDouble() - 0.5, 0.0, this.random.nextDouble() - 0.5).normalize();
      } else {
         awayDirection = awayDirection.normalize();
      }

      double horizDist = 8.0 + this.random.nextDouble() * 6.0;
      double targetX = this.getX() + awayDirection.x * horizDist + (this.random.nextDouble() - 0.5) * 3.0;
      double targetZ = this.getZ() + awayDirection.z * horizDist + (this.random.nextDouble() - 0.5) * 3.0;
      double targetY = this.clampFlightTargetY(this.getY() + 6.0 + this.random.nextDouble() * 4.0);
      this.flightTarget = new Vec3(targetX, targetY, targetZ);
      this.isInFlight = true;
      this.flightPhase = RedCrownedCraneEntity.FlightPhase.TAKEOFF;
      this.phaseTimer = 10;
      this.flightCooldown = 80;
      this.targetVelocity = new Vec3(awayDirection.x * 0.5, 0.6, awayDirection.z * 0.5);
      this.isResting = false;
      this.restTimer = 0;
      this.flightTicksActive = 0;
      this.previousDistanceToTarget = Double.NaN;
      this.distanceIncreasingCounter = 0;
   }

   private void updateFlightMovement() {
      Vec3 toTarget = this.flightTarget.subtract(this.position());
      double distanceToTarget = toTarget.length();
      if (!Double.isNaN(this.previousDistanceToTarget)) {
         if (distanceToTarget > this.previousDistanceToTarget + 0.5) {
            this.distanceIncreasingCounter++;
         } else {
            this.distanceIncreasingCounter = 0;
         }

         if (this.distanceIncreasingCounter > 20) {
            this.endFlight();
            this.previousDistanceToTarget = Double.NaN;
            this.distanceIncreasingCounter = 0;
            return;
         }
      }

      this.previousDistanceToTarget = distanceToTarget;
      this.updateFlightPhase(distanceToTarget);
      this.calculateTargetVelocity(toTarget, distanceToTarget);
      if (this.phaseTimer > 0) {
         this.phaseTimer--;
      }

      if (distanceToTarget < 2.0 || this.onGround() && this.flightPhase == RedCrownedCraneEntity.FlightPhase.LANDING) {
         this.endFlight();
      }
   }

   private void updateFlightPhase(double distanceToTarget) {
      double currentHeight = this.getY();
      double targetHeight = this.flightTarget.y;
      switch (this.flightPhase) {
         case TAKEOFF:
            if (currentHeight > targetHeight + 6.0) {
               this.flightPhase = RedCrownedCraneEntity.FlightPhase.DESCENDING;
               this.phaseTimer = 40;
            } else if (this.phaseTimer <= 0) {
               this.flightPhase = RedCrownedCraneEntity.FlightPhase.ASCENDING;
               this.phaseTimer = 60;
            }
            break;
         case ASCENDING:
            if (currentHeight > targetHeight + 6.0) {
               this.flightPhase = RedCrownedCraneEntity.FlightPhase.DESCENDING;
               this.phaseTimer = 40;
            } else if (currentHeight >= targetHeight * 0.8 || this.phaseTimer <= 0) {
               this.flightPhase = RedCrownedCraneEntity.FlightPhase.GLIDING;
               this.phaseTimer = 100;
            }
            break;
         case GLIDING:
            if (distanceToTarget < 15.0 || this.phaseTimer <= 0) {
               this.flightPhase = RedCrownedCraneEntity.FlightPhase.DESCENDING;
               this.phaseTimer = 40;
            }
            break;
         case DESCENDING:
            if (currentHeight < targetHeight + 5.0 || this.phaseTimer <= 0) {
               this.flightPhase = RedCrownedCraneEntity.FlightPhase.LANDING;
               this.phaseTimer = 30;
            }
         case LANDING:
      }
   }

   private void calculateTargetVelocity(Vec3 toTarget, double distance) {
      Vec3 horiz = new Vec3(toTarget.x, 0.0, toTarget.z);
      double horizDist = horiz.length();
      Vec3 horizDir = horizDist > 1.0E-6 ? horiz.normalize() : Vec3.ZERO;
      double horizontalSpeed;
      double verticalSpeed;
      switch (this.flightPhase) {
         case TAKEOFF:
            horizontalSpeed = 0.35;
            verticalSpeed = 0.45;
            break;
         case ASCENDING:
            horizontalSpeed = 0.5;
            verticalSpeed = 0.25;
            break;
         case GLIDING:
            horizontalSpeed = 0.6;
            verticalSpeed = -0.05;
            double flapPhase = this.tickCount % 40 / 40.0 * Math.PI * 2.0;
            verticalSpeed += Math.sin(flapPhase) * 0.02;
            break;
         case DESCENDING:
            horizontalSpeed = 0.4;
            verticalSpeed = -0.15;
            break;
         case LANDING:
            horizontalSpeed = 0.2;
            verticalSpeed = -0.25;
            break;
         default:
            horizontalSpeed = 0.0;
            verticalSpeed = 0.0;
      }

      if (horizDist < 6.0) {
         horizontalSpeed *= horizDist / 6.0;
      }

      double swayPhase = this.tickCount % 60 / 60.0 * Math.PI * 2.0;
      double sway = Math.sin(swayPhase) * 0.04;
      Vec3 sideways = horizDir.equals(Vec3.ZERO) ? Vec3.ZERO : new Vec3(-horizDir.z, 0.0, horizDir.x);
      double dx = horizDir.x * horizontalSpeed + sideways.x * sway;
      double dz = horizDir.z * horizontalSpeed + sideways.z * sway;
      this.targetVelocity = new Vec3(dx, verticalSpeed, dz);
   }

   private void applyVelocitySmoothing() {
      Vec3 currentVelocity = this.getDeltaMovement();

      double smoothFactor = switch (this.flightPhase) {
         case TAKEOFF -> 0.3;
         case ASCENDING -> 0.25;
         case GLIDING -> 0.15;
         case DESCENDING -> 0.2;
         case LANDING -> 0.25;
         default -> 0.4;
      };
      Vec3 newVelocity = new Vec3(
         this.lerp(currentVelocity.x, this.targetVelocity.x, smoothFactor),
         this.lerp(currentVelocity.y, this.targetVelocity.y, smoothFactor),
         this.lerp(currentVelocity.z, this.targetVelocity.z, smoothFactor)
      );
      newVelocity = new Vec3(this.clamp(newVelocity.x, -0.8, 0.8), this.clamp(newVelocity.y, -1.2, 1.2), this.clamp(newVelocity.z, -0.8, 0.8));
      double hvx = newVelocity.x;
      double hvz = newVelocity.z;
      double horizLen = Math.sqrt(hvx * hvx + hvz * hvz);
      if (horizLen > 1.0E-6) {
         Vec3 desiredHoriz = this.targetVelocity.length() > 1.0E-6
            ? new Vec3(this.targetVelocity.x, 0.0, this.targetVelocity.z).normalize()
            : new Vec3(hvx, 0.0, hvz).normalize();
         Vec3 side = new Vec3(-desiredHoriz.z, 0.0, desiredHoriz.x);
         double forwardComp = hvx * desiredHoriz.x + hvz * desiredHoriz.z;
         double sideComp = hvx * side.x + hvz * side.z;
         sideComp *= 0.55;
         double finalHx = desiredHoriz.x * forwardComp + side.x * sideComp;
         double finalHz = desiredHoriz.z * forwardComp + side.z * sideComp;
         newVelocity = new Vec3(finalHx, newVelocity.y, finalHz);
         this.setDeltaMovement(newVelocity);
         double desiredYaw = Math.atan2(newVelocity.z, newVelocity.x) * (180.0 / Math.PI) - 90.0;
         double currentYaw = this.getYRot();
         double yawDiff = this.wrapDegrees(desiredYaw - currentYaw);
         double yawChange = yawDiff * Math.min(1.0, smoothFactor * 2.5);
         this.setYRot((float)(currentYaw + yawChange));
         this.yHeadRot = this.getYRot();
         this.yBodyRot = this.yHeadRot;
      } else {
         this.setDeltaMovement(newVelocity);
      }
   }

   private double wrapDegrees(double deg) {
      deg %= 360.0;
      if (deg >= 180.0) {
         deg -= 360.0;
      }

      if (deg < -180.0) {
         deg += 360.0;
      }

      return deg;
   }

   private void endFlight() {
      this.isInFlight = false;
      this.flightTarget = null;
      this.flightPhase = RedCrownedCraneEntity.FlightPhase.GROUNDED;
      this.phaseTimer = 0;
      this.targetVelocity = Vec3.ZERO;
      this.flightTicksActive = 0;
      Vec3 motion = this.getDeltaMovement();
      this.setDeltaMovement(0.0, 0.0, 0.0);

      try {
         this.getNavigation().stop();
      } catch (Throwable var4) {
      }

      this.isResting = true;
      this.restTimer = 200;

      try {
         this.getNavigation().stop();
      } catch (Throwable var3) {
      }
   }

   private void updateIdleAnimations() {
      if (this.drinkCooldownTimer > 0) {
         this.drinkCooldownTimer--;
      }

      if (this.preenCooldownTimer > 0) {
         this.preenCooldownTimer--;
      }

      if (this.drinkAnimationTimer > 0) {
         this.drinkAnimationTimer--;
         if (this.drinkAnimationTimer <= 0) {
            this.setPlayingDrinkAnimation(false);
         }
      }

      if (this.preenAnimationTimer > 0) {
         this.preenAnimationTimer--;
         if (this.preenAnimationTimer <= 0) {
            this.setPlayingFeatherAnimation(false);
         }
      }

      boolean canIdle = this.onGround() && !this.isInFlight && !this.isResting && this.getNavigation().isDone();
      if (!canIdle) {
         if (this.isPlayingDrinkAnimation()) {
            this.setPlayingDrinkAnimation(false);
            this.drinkAnimationTimer = 0;
         }

         if (this.isPlayingFeatherAnimation()) {
            this.setPlayingFeatherAnimation(false);
            this.preenAnimationTimer = 0;
         }
      } else {
         Vec3 vel = this.getDeltaMovement();
         double horizSq = vel.x * vel.x + vel.z * vel.z;
         double idleThresholdSq = 1.0E-4;
         float moveFactor = this.getMoveAnimationFactor();
         if (!(horizSq > idleThresholdSq) && !(moveFactor > 0.001F)) {
            float serverMoveFactor = this.getMoveAnimationFactor();
            if (serverMoveFactor < 0.001F) {
               if (!this.isPlayingDrinkAnimation() && this.drinkCooldownTimer <= 0 && this.random.nextInt(1000) < 8) {
                  this.setPlayingDrinkAnimation(true);
                  this.drinkAnimationTimer = 60;
                  this.drinkCooldownTimer = 200 + this.random.nextInt(200);
               }

               if (!this.isPlayingFeatherAnimation() && this.preenCooldownTimer <= 0 && this.random.nextInt(1000) < 10) {
                  this.setPlayingFeatherAnimation(true);
                  this.preenAnimationTimer = 80;
                  this.preenCooldownTimer = 300 + this.random.nextInt(300);
               }
            }
         } else {
            if (this.isPlayingDrinkAnimation()) {
               this.setPlayingDrinkAnimation(false);
               this.drinkAnimationTimer = 0;
            }

            if (this.isPlayingFeatherAnimation()) {
               this.setPlayingFeatherAnimation(false);
               this.preenAnimationTimer = 0;
            }
         }
      }
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_DRINKING, false);
      builder.define(DATA_PREENING, false);
   }

   private void setPlayingDrinkAnimation(boolean v) {
      this.playingDrinkAnimation = v;

      try {
         this.entityData.set(DATA_DRINKING, v);
      } catch (Throwable var3) {
      }
   }

   private void setPlayingFeatherAnimation(boolean v) {
      this.playingFeatherAnimation = v;

      try {
         this.entityData.set(DATA_PREENING, v);
      } catch (Throwable var3) {
      }
   }

   private double lerp(double start, double end, double factor) {
      return start + (end - start) * factor;
   }

   private double clamp(double value, double min, double max) {
      return Math.max(min, Math.min(max, value));
   }

   private double clampFlightTargetY(double requestedY) {
      double maxAbove = 12.0;
      double maxY = this.getY() + maxAbove;
      return Math.min(requestedY, maxY);
   }

   public static boolean checkRedCrownedCraneSpawnRules(
      EntityType<RedCrownedCraneEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
      try {
         BlockState below = level.getBlockState(pos.below());
         if (below.getFluidState().is(FluidTags.WATER)) {
            return false;
         }

         if (spawnType == EntitySpawnReason.SPAWN_ITEM_USE) {
            return checkMobSpawnRules(type, level, spawnType, pos, random);
         }

         try {
            if (level instanceof Level lv) {
               int sea = lv.getSeaLevel();
               if (pos.getY() <= sea) {
                  return false;
               }
            }
         } catch (Throwable var15) {
         }

         try {
            int maxLook = 8;
            boolean foundSolidNearby = false;

            for (int dx = -1; dx <= 1 && !foundSolidNearby; dx++) {
               for (int dz = -1; dz <= 1 && !foundSolidNearby; dz++) {
                  BlockPos base = pos.offset(dx, 0, dz);

                  for (int i = 1; i <= maxLook; i++) {
                     BlockPos check = base.below(i);
                     BlockState bs = level.getBlockState(check);
                     if (!bs.isAir()) {
                        if (!bs.getFluidState().is(FluidTags.WATER)) {
                           foundSolidNearby = true;
                        }
                        break;
                     }
                  }
               }
            }

            if (!foundSolidNearby) {
               return false;
            }
         } catch (Throwable var16) {
         }

         try {
            TagKey<Block> tag = TagKey.create(Registries.BLOCK, Identifier.parse("sengoku:red_crowned_crane_spawnable_on"));
            if (!below.is(tag)) {
               return false;
            }
         } catch (Throwable var14) {
         }
      } catch (Throwable var17) {
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   public boolean isFlying() {
      return this.isInFlight || this.airborneTicks > 6;
   }

   public boolean isPlayingDrinkAnimation() {
      try {
         return (Boolean)this.entityData.get(DATA_DRINKING);
      } catch (Throwable ignored) {
         return this.playingDrinkAnimation;
      }
   }

   public boolean isPlayingFeatherAnimation() {
      try {
         return (Boolean)this.entityData.get(DATA_PREENING);
      } catch (Throwable ignored) {
         return this.playingFeatherAnimation;
      }
   }

   public float getMoveAnimationFactor() {
      return this.moveAnimationFactor;
   }

   public RedCrownedCraneEntity.FlightPhase getFlightPhase() {
      return this.flightPhase;
   }

   public void startTakeoff() {
      if (this.onGround() && !this.isInFlight) {
         Vec3 randomDirection = new Vec3((this.random.nextDouble() - 0.5) * 2.0, 0.0, (this.random.nextDouble() - 0.5) * 2.0).normalize();
         double targetX = this.getX() + randomDirection.x * 20.0;
         double targetZ = this.getZ() + randomDirection.z * 20.0;
         double targetY = this.clampFlightTargetY(this.getY() + 15.0);
         this.flightTarget = new Vec3(targetX, targetY, targetZ);
         this.isInFlight = true;
         this.flightPhase = RedCrownedCraneEntity.FlightPhase.TAKEOFF;
         this.phaseTimer = 20;
         this.targetVelocity = new Vec3(randomDirection.x * 0.3, 0.5, randomDirection.z * 0.3);
         this.previousDistanceToTarget = Double.NaN;
         this.distanceIncreasingCounter = 0;
      }
   }

   public SoundEvent getAmbientSound() {
      return SoundRegistry.RED_CROWNED_CRANE_AMBIENT;
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return SoundRegistry.RED_CROWNED_CRANE_HURT;
   }

   public SoundEvent getDeathSound() {
      return SoundRegistry.RED_CROWNED_CRANE_DEATH;
   }

   @Override
   public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }

   private enum FlightPhase {
      GROUNDED,
      TAKEOFF,
      ASCENDING,
      GLIDING,
      DESCENDING,
      LANDING;
   }
}
