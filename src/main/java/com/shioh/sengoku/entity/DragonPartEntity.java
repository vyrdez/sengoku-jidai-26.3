package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DragonPartEntity extends Monster {
   private static final EntityDataAccessor<Integer> DATA_PARENT_ID = SynchedEntityData.defineId(DragonPartEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART_NUMBER = SynchedEntityData.defineId(DragonPartEntity.class, EntityDataSerializers.INT);
   private static final float SEGMENT_DISTANCE = 1.5F;
   private static final double DRAGON_PART_END_DISTANCE = 1.5;
   private static final double DRAGON_TAIL_DISTANCE = 3.125;
   private static final double MIN_SPACING_FACTOR = 0.98;
   private static final double DEBUG_LOOK_LINE_LENGTH = 2.0;
   private static final double TAIL_ANCHOR_BACK_OFFSET = 6.0;
   private static final double PERCH_ORBIT_RADIUS = 9.5;
   private static final double PERCH_ORBIT_RADIUS_STEP = 0.08;
   private static final float PERCH_ORBIT_SPEED_DEG = 5.0F;
   private static final double PERCH_ORBIT_CENTER_Y = 5.5;
   private static final double PERCH_ORBIT_HEIGHT_WAVE = 0.6;
   private static final double PERCH_ORBIT_TRAIL_STEP = 0.24;
   private static final double LATE_LANDING_PODIUM_RADIUS = 34.0;
   private static final double LATE_LANDING_MAX_SPEED_SQR = 0.16;
   private static final double PART_RENDER_DISTANCE_BLOCKS = 320.0;
   private static final double TAIL_ANCHOR_Y_OFFSET = 0.0;
   @Nullable
   private EnderDragon parentDragon;
   @Nullable
   private UUID parentUuid;
   private int partNumber = 1;

   @Nullable
   public EnderDragon getParentDragon() {
      return this.parentDragon;
   }

   public DragonPartEntity(EntityType<? extends DragonPartEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPersistenceRequired();
      this.setNoAi(true);
   }

   public DragonPartEntity(EntityType<? extends DragonPartEntity> type, Level level, EnderDragon parent, int partNumber) {
      this(type, level);
      this.parentDragon = parent;
      this.parentUuid = parent.getUUID();
      this.partNumber = Math.max(1, partNumber);
      this.entityData.set(DATA_PARENT_ID, parent.getId());
      this.entityData.set(DATA_PART_NUMBER, this.partNumber);
      Vec3 anchor = this.getDragonTailAnchor();
      Vec3 look = parent.getLookAngle().normalize();
      if (look.lengthSqr() < 1.0E-4) {
         look = Vec3.directionFromRotation(0.0F, parent.getYRot());
      }

      Vec3 spawnPos = anchor.subtract(look.scale(1.5F * (this.partNumber - 1)));
      this.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
      this.setYRot(parent.getYRot());
      this.yBodyRot = this.getYRot();
      this.setYHeadRot(this.getYRot());
      this.setXRot(parent.getXRot());
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_PARENT_ID, -1);
      builder.define(DATA_PART_NUMBER, 1);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.FOLLOW_RANGE, 0.0);
   }

   public void tick() {
      super.tick();
      this.fallDistance = 0.0F;
      if (!this.level().isClientSide()) {
         if (!this.resolveParent()) {
            this.discard();
            return;
         }

         this.followSegment();
      }
   }

   private boolean resolveParent() {
      if (this.parentDragon != null && this.parentDragon.isAlive()) {
         return true;
      }

      if (this.level() instanceof ServerLevel serverLevel) {
         int parentId = (Integer)this.entityData.get(DATA_PARENT_ID);
         if (parentId >= 0 && serverLevel.getEntity(parentId) instanceof EnderDragon dragon && dragon.isAlive()) {
            this.parentDragon = dragon;
            this.parentUuid = dragon.getUUID();
            return true;
         } else if (this.parentUuid != null && serverLevel.getEntity(this.parentUuid) instanceof EnderDragon dragon && dragon.isAlive()) {
            this.parentDragon = dragon;
            this.entityData.set(DATA_PARENT_ID, dragon.getId());
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void followSegment() {
      if (this.parentDragon != null) {
         int index = Math.max(1, (Integer)this.entityData.get(DATA_PART_NUMBER));
         if (this.isPerching()) {
            this.orbitDuringPerch(index);
         } else {
            Entity previous = null;
            if (index <= 1) {
               Vec3 leadPos = this.getDragonTailAnchor();
               Vec3 parentLook = this.parentDragon.getLookAngle().normalize();
               if (parentLook.lengthSqr() < 1.0E-6) {
                  parentLook = Vec3.directionFromRotation(this.parentDragon.getXRot(), this.parentDragon.getYRot());
               }

               double horiz = Math.sqrt(parentLook.x * parentLook.x + parentLook.z * parentLook.z);
               float leadYaw = (float)(Mth.atan2(parentLook.z, parentLook.x) * (180.0 / Math.PI)) - 90.0F;
               float leadPitch = (float)(-Mth.atan2(parentLook.y, horiz) * (180.0 / Math.PI));
               this.setPos(leadPos.x, leadPos.y, leadPos.z);
               this.setYRot(leadYaw);
               this.yBodyRot = leadYaw;
               this.setYHeadRot(leadYaw);
               this.setXRot(leadPitch);
            } else {
               previous = this.findPreviousPart(index - 1);
               Vec3 leadPos;
               float leadYaw;
               float leadPitch;
               if (previous == null) {
                  leadPos = this.getDragonTailAnchor();
                  leadYaw = this.parentDragon.getYRot();
                  leadPitch = this.parentDragon.getXRot();
               } else {
                  leadPos = previous.position();
                  leadYaw = previous.getYRot();
                  leadPitch = previous.getXRot();
               }

               Vec3 leadEye = previous != null ? previous.getEyePosition() : leadPos;
               Vec3 currentEye = this.getEyePosition();
               Vec3 eyeToLead = leadEye.subtract(currentEye);
               Vec3 targetLook = eyeToLead.lengthSqr() >= 1.0E-6 ? eyeToLead.normalize() : Vec3.directionFromRotation(leadPitch, leadYaw);
               Vec3 currentLook = Vec3.directionFromRotation(this.getXRot(), this.getYRot()).normalize();
               double lookDot = Mth.clamp(currentLook.dot(targetLook), -1.0, 1.0);
               float angularErrorDeg = (float)Math.toDegrees(Math.acos(lookDot));
               float maxAngularStepDeg = Mth.clamp(10.0F + angularErrorDeg * 0.45F - index * 0.35F, 8.0F, 42.0F);
               Vec3 smoothedLook = rotateTowards(currentLook, targetLook, maxAngularStepDeg);
               double horizDistance = Math.sqrt(smoothedLook.x * smoothedLook.x + smoothedLook.z * smoothedLook.z);
               float smoothedYaw = (float)(Mth.atan2(smoothedLook.z, smoothedLook.x) * (180.0 / Math.PI)) - 90.0F;
               float smoothedPitch = (float)(-Mth.atan2(smoothedLook.y, horizDistance) * (180.0 / Math.PI));
               smoothedPitch = Mth.clamp(smoothedPitch, -89.9F, 89.9F);
               Vec3 snappedEye = leadEye.subtract(smoothedLook.scale(2.0));
               double eyeHeight = this.getEyeHeight(this.getPose());
               Vec3 snappedFeet = snappedEye.subtract(0.0, eyeHeight, 0.0);
               this.setPos(snappedFeet.x, snappedFeet.y, snappedFeet.z);
               this.setYRot(smoothedYaw);
               this.yBodyRot = smoothedYaw;
               this.setYHeadRot(smoothedYaw);
               this.setXRot(smoothedPitch);
            }
         }
      }
   }

   private void orbitDuringPerch(int index) {
      if (this.parentDragon != null) {
         if (index <= 1) {
            double radius = 9.5;
            double orbitAngle = Math.toRadians(this.parentDragon.tickCount * 5.0F % 360.0);
            Vec3 center = this.parentDragon.position().add(0.0, 5.5, 0.0);
            double orbitX = Math.cos(orbitAngle) * radius;
            double orbitZ = Math.sin(orbitAngle) * radius;
            double orbitY = center.y + Math.sin(orbitAngle * 2.0) * 0.6;
            Vec3 targetPos = new Vec3(center.x + orbitX, orbitY, center.z + orbitZ);
            Vec3 tangent = new Vec3(-Math.sin(orbitAngle), 0.15 * Math.cos(orbitAngle * 2.0), Math.cos(orbitAngle)).normalize();
            double horizDistance = Math.sqrt(tangent.x * tangent.x + tangent.z * tangent.z);
            float yaw = (float)(Mth.atan2(tangent.z, tangent.x) * (180.0 / Math.PI)) - 90.0F;
            yaw = Mth.wrapDegrees(yaw + 180.0F);
            float pitch = (float)(-Mth.atan2(tangent.y, horizDistance) * (180.0 / Math.PI));
            pitch = Mth.clamp(pitch, -89.9F, 89.9F);
            this.setPos(targetPos.x, targetPos.y, targetPos.z);
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.setYHeadRot(yaw);
            this.setXRot(pitch);
         } else {
            Entity previous = this.findPreviousPart(index - 1);
            if (previous != null) {
               Vec3 leadEye = previous.getEyePosition();
               Vec3 currentEye = this.getEyePosition();
               Vec3 eyeToLead = leadEye.subtract(currentEye);
               Vec3 targetLook = eyeToLead.lengthSqr() >= 1.0E-6 ? eyeToLead.normalize() : Vec3.directionFromRotation(previous.getXRot(), previous.getYRot());
               Vec3 currentLook = Vec3.directionFromRotation(this.getXRot(), this.getYRot()).normalize();
               double lookDot = Mth.clamp(currentLook.dot(targetLook), -1.0, 1.0);
               float angularErrorDeg = (float)Math.toDegrees(Math.acos(lookDot));
               float maxAngularStepDeg = Mth.clamp(6.0F + angularErrorDeg * 0.3F, 4.0F, 25.0F);
               Vec3 smoothedLook = rotateTowards(currentLook, targetLook, maxAngularStepDeg);
               double horizDistance = Math.sqrt(smoothedLook.x * smoothedLook.x + smoothedLook.z * smoothedLook.z);
               float smoothedYaw = (float)(Mth.atan2(smoothedLook.z, smoothedLook.x) * (180.0 / Math.PI)) - 90.0F;
               float smoothedPitch = (float)(-Mth.atan2(smoothedLook.y, horizDistance) * (180.0 / Math.PI));
               smoothedPitch = Mth.clamp(smoothedPitch, -89.9F, 89.9F);
               double segmentLength = this.getPreferredDistanceToLead(previous);
               Vec3 snappedEye = leadEye.subtract(smoothedLook.scale(segmentLength));
               double eyeHeight = this.getEyeHeight(this.getPose());
               Vec3 snappedFeet = snappedEye.subtract(0.0, eyeHeight, 0.0);
               this.setPos(snappedFeet.x, snappedFeet.y, snappedFeet.z);
               this.setYRot(smoothedYaw);
               this.yBodyRot = smoothedYaw;
               this.setYHeadRot(smoothedYaw);
               this.setXRot(smoothedPitch);
            }
         }
      }
   }

   private boolean isPerching() {
      if (this.parentDragon == null) {
         return false;
      }

      EnderDragonPhase<?> currentPhase = this.parentDragon.getPhaseManager().getCurrentPhase().getPhase();
      if (currentPhase == EnderDragonPhase.LANDING || currentPhase == EnderDragonPhase.LANDING_APPROACH) {
         Vec3 pos = this.parentDragon.position();
         double horizontalDistToCenter = Math.sqrt(pos.x * pos.x + pos.z * pos.z);
         double speedSqr = this.parentDragon.getDeltaMovement().lengthSqr();
         if (horizontalDistToCenter <= 34.0 && speedSqr <= 0.16) {
            return true;
         }
      }

      return currentPhase == EnderDragonPhase.SITTING_SCANNING
         || currentPhase == EnderDragonPhase.SITTING_ATTACKING
         || currentPhase == EnderDragonPhase.SITTING_FLAMING;
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      double maxDistance = 102400.0;
      return distance < maxDistance;
   }

   private static Vec3 rotateTowards(Vec3 from, Vec3 to, float maxDegrees) {
      Vec3 fromNorm = from.lengthSqr() > 1.0E-8 ? from.normalize() : new Vec3(0.0, 0.0, 1.0);
      Vec3 toNorm = to.lengthSqr() > 1.0E-8 ? to.normalize() : fromNorm;
      double dot = Mth.clamp(fromNorm.dot(toNorm), -1.0, 1.0);
      if (dot >= 0.999999) {
         return toNorm;
      }

      double angle = Math.acos(dot);
      double maxRadians = Math.toRadians(maxDegrees);
      if (angle <= maxRadians) {
         return toNorm;
      }

      double t = maxRadians / angle;
      double sinAngle = Math.sin(angle);
      if (sinAngle < 1.0E-8) {
         return toNorm;
      }

      double fromWeight = Math.sin((1.0 - t) * angle) / sinAngle;
      double toWeight = Math.sin(t * angle) / sinAngle;
      Vec3 blended = fromNorm.scale(fromWeight).add(toNorm.scale(toWeight));
      return blended.lengthSqr() > 1.0E-8 ? blended.normalize() : toNorm;
   }

   @Nullable
   private Entity findPreviousPart(int previousNumber) {
      if (this.level() instanceof ServerLevel serverLevel) {
         for (DragonPartEntity part : serverLevel.getEntitiesOfClass(DragonPartEntity.class, this.parentDragon.getBoundingBox().inflate(96.0))) {
            if (part != this
               && part.parentDragon != null
               && this.parentDragon != null
               && part.parentDragon.getUUID().equals(this.parentDragon.getUUID())
               && part.getPartNumber() == previousNumber
               && part.isAlive()) {
               return part;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private Vec3 getDragonTailAnchor() {
      if (this.parentDragon == null) {
         return this.position();
      }

      Vec3 look = this.parentDragon.getLookAngle().normalize();
      if (look.lengthSqr() < 1.0E-4) {
         look = Vec3.directionFromRotation(0.0F, this.parentDragon.getYRot());
      }

      Vec3 headPos = new Vec3(this.parentDragon.getX(), this.parentDragon.getY(), this.parentDragon.getZ());
      return headPos.subtract(look.scale(6.0)).add(0.0, 0.0, 0.0);
   }

   public boolean isPushable() {
      return false;
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      return this.parentDragon != null && this.parentDragon.isAlive() ? this.parentDragon.hurtServer(serverLevel, source, amount * 0.35F) : super.hurtServer(serverLevel, source, amount);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      int id = this.parentDragon != null ? this.parentDragon.getId() : (Integer)this.entityData.get(DATA_PARENT_ID);
      tag.putInt("ParentId", id);
      if (this.parentUuid != null) {
         tag.storeNullable("ParentUuid", net.minecraft.core.UUIDUtil.CODEC, this.parentUuid);
      }

      tag.putInt("PartNumber", (Integer)this.entityData.get(DATA_PART_NUMBER));
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(DATA_PARENT_ID, tag.getIntOr("ParentId", 0));
      tag.read("ParentUuid", net.minecraft.core.UUIDUtil.CODEC).ifPresent(u -> this.parentUuid = u);

      this.partNumber = Math.max(1, tag.getIntOr("PartNumber", 1));
      this.entityData.set(DATA_PART_NUMBER, this.partNumber);
   }

   public int getPartNumber() {
      return (Integer)this.entityData.get(DATA_PART_NUMBER);
   }

   public void setParentDragon(EnderDragon dragon, int number) {
      this.parentDragon = dragon;
      this.parentUuid = dragon.getUUID();
      this.partNumber = Math.max(1, number);
      this.entityData.set(DATA_PARENT_ID, dragon.getId());
      this.entityData.set(DATA_PART_NUMBER, this.partNumber);
   }

   public double getPreferredDistanceToLead(@Nullable Entity lead) {
      if (this instanceof DragonNeckEntity) {
         return 3.0;
      } else if (lead instanceof DragonNeckEntity) {
         return 3.0;
      } else if (this instanceof DragonPartEndEntity) {
         return 1.5;
      } else {
         return this instanceof DragonTailEntity ? 3.125 : 1.5;
      }
   }

   public boolean isOwnedBy(EnderDragon dragon) {
      if (dragon == null) {
         return false;
      } else if (this.parentDragon != null && this.parentDragon.getUUID().equals(dragon.getUUID())) {
         return true;
      } else {
         return this.parentUuid != null && this.parentUuid.equals(dragon.getUUID()) ? true : (Integer)this.entityData.get(DATA_PARENT_ID) == dragon.getId();
      }
   }
}
