package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class OmukadePartEntity extends Monster {
   private static final EntityDataAccessor<Integer> DATA_PARENT_ID = SynchedEntityData.defineId(OmukadePartEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART_NUMBER = SynchedEntityData.defineId(OmukadePartEntity.class, EntityDataSerializers.INT);
   private static final float SEGMENT_DISTANCE = 1.05F;
   private static final double MIN_SPACING_FACTOR = 0.88;
   private static final double MOVE_START_STEP_SQR = 9.0E-4;
   private static final double MOVE_STOP_STEP_SQR = 1.6E-4;
   @Nullable
   private OmukadeEntity parentOmukade;
   private int partNumber = 1;
   private boolean chainMotionActive = false;

   public OmukadePartEntity(EntityType<? extends OmukadePartEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPersistenceRequired();
   }

   public OmukadePartEntity(EntityType<? extends OmukadePartEntity> type, Level level, OmukadeEntity parent, int partNumber) {
      this(type, level);
      this.parentOmukade = parent;
      this.partNumber = partNumber;
      this.entityData.set(DATA_PARENT_ID, parent.getId());
      this.entityData.set(DATA_PART_NUMBER, partNumber);
      Vec3 behind = parent.getLookAngle().normalize().scale(-1.05F * partNumber);
      this.setPos(parent.getX() + behind.x, parent.getY(), parent.getZ() + behind.z);
      this.setYRot(parent.getYRot());
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_PARENT_ID, -1);
      builder.define(DATA_PART_NUMBER, 1);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.FOLLOW_RANGE, 0.0);
   }

   protected void registerGoals() {
      super.registerGoals();
   }

   public void tick() {
      super.tick();
      Vec3 movement = this.getDeltaMovement();
      double horizSpeedSq = movement.x * movement.x + movement.z * movement.z;
      if (horizSpeedSq > 1.0E-4) {
         float targetYaw = (float)Math.toDegrees(Math.atan2(-movement.x, movement.z));
         float diff = Mth.wrapDegrees(targetYaw - this.getYRot());
         float corrected = this.getYRot() + diff * 0.45F;
         this.setYRot(corrected);
         this.yBodyRot = corrected;
         this.setYHeadRot(corrected);
      }

      this.fallDistance = 0.0F;
      if (!this.level().isClientSide()) {
         if (this.parentOmukade == null || !this.parentOmukade.isAlive()) {
            int parentId = (Integer)this.entityData.get(DATA_PARENT_ID);
            if (parentId >= 0 && this.level() instanceof ServerLevel serverLevel) {
               if (!(serverLevel.getEntity(parentId) instanceof OmukadeEntity omukade)) {
                  this.discard();
                  return;
               }

               this.parentOmukade = omukade;
            }
         }

         if (this.parentOmukade != null && this.parentOmukade.isAlive()) {
            this.followSegment();
         }
      }
   }

   public boolean isPushable() {
      return false;
   }

   private void followSegment() {
      Entity lead = this.resolveLeadEntity();
      if (lead != null) {
         if (this.parentOmukade != null) {
            Vec3 headNow = this.parentOmukade.position();
            Vec3 headPrev = new Vec3(this.parentOmukade.xo, this.parentOmukade.yo, this.parentOmukade.zo);
            double headStepSqr = headNow.distanceToSqr(headPrev);
            if (this.chainMotionActive) {
               if (headStepSqr < 1.6E-4) {
                  this.chainMotionActive = false;
               }
            } else if (headStepSqr > 9.0E-4) {
               this.chainMotionActive = true;
            }
         }

         Vec3 leadPos = lead.position();
         Vec3 current = this.position();
         Vec3 offsetFromLead = current.subtract(leadPos);
         double currentDistance = offsetFromLead.length();
         double minSpacing = 0.9239999580383301;
         if (currentDistance > 1.0E-4 && currentDistance < minSpacing) {
            Vec3 away = offsetFromLead.normalize();
            Vec3 uncrunched = leadPos.add(away.scale(1.05F));
            this.setPos(uncrunched.x, uncrunched.y, uncrunched.z);
            current = uncrunched;
            currentDistance = 1.05F;
         }

         int partIndex = Math.max(1, (Integer)this.entityData.get(DATA_PART_NUMBER));
         double tailFactor = Mth.clamp((partIndex - 1) / 6.0, 0.0, 1.0);
         Vec3 leadMotion = lead.position().subtract(lead.xo, lead.yo, lead.zo);
         double leadMotionSq = leadMotion.lengthSqr();
         Vec3 motionAway;
         if (leadMotionSq >= 1.0E-6) {
            motionAway = leadMotion.normalize().scale(-1.0);
         } else {
            Vec3 lookDir = lead.getLookAngle().normalize();
            if (lookDir.lengthSqr() < 1.0E-4) {
               lookDir = Vec3.directionFromRotation(0.0F, lead.getYRot());
            }

            motionAway = lookDir.scale(-1.0);
         }

         Vec3 localAway = offsetFromLead.lengthSqr() >= 1.0E-4 ? offsetFromLead.normalize() : motionAway;
         double speedBlend = Mth.clamp((leadMotionSq - 4.0E-5) / 0.003, 0.0, 1.0);
         double motionWeight = speedBlend * (1.0 - tailFactor * 0.75);
         Vec3 blendedAway = localAway.lerp(motionAway, motionWeight).normalize();
         Vec3 desired = leadPos.add(blendedAway.scale(1.05F));
         double tightness = Mth.clamp(0.96 - (partIndex - 1) * 0.07, 0.65, 0.92);
         Vec3 next = this.chainMotionActive ? current.lerp(desired, tightness) : desired;
         this.setPos(next.x, next.y, next.z);
         Vec3 dirToLead = leadPos.subtract(next);
         float targetYaw = (float)(Math.toDegrees(Mth.atan2(dirToLead.z, dirToLead.x)) - 90.0);
         float maxYawStepBase = (float)Mth.lerp(tailFactor, 12.0, 3.0);
         float yawDiff = Math.abs(Mth.wrapDegrees(targetYaw - this.getYRot()));
         float maxYawStep = Mth.clamp(maxYawStepBase + yawDiff * 0.7F, maxYawStepBase, 90.0F);
         float smoothedYaw = Mth.approachDegrees(this.getYRot(), targetYaw, maxYawStep);
         this.setYRot(smoothedYaw);
         this.setYBodyRot(smoothedYaw);
         this.setYHeadRot(smoothedYaw);
      }
   }

   @Nullable
   private Entity resolveLeadEntity() {
      if (this.parentOmukade != null && this.parentOmukade.isAlive()) {
         int partIndex = (Integer)this.entityData.get(DATA_PART_NUMBER);
         if (partIndex <= 1) {
            return this.parentOmukade;
         } else if (this.level() instanceof ServerLevel serverLevel) {
            int previousId = this.parentOmukade.getPartId(partIndex - 1);
            Entity previous = previousId >= 0 ? serverLevel.getEntity(previousId) : null;
            return (Entity)(previous != null ? previous : this.parentOmukade);
         } else {
            return this.parentOmukade;
         }
      } else {
         return null;
      }
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      if (this.parentOmukade != null) {
         tag.putInt("ParentId", this.parentOmukade.getId());
      } else {
         tag.putInt("ParentId", (Integer)this.entityData.get(DATA_PARENT_ID));
      }

      tag.putInt("PartNumber", this.partNumber);
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(DATA_PARENT_ID, tag.getIntOr("ParentId", 0));
      this.partNumber = tag.getIntOr("PartNumber", 0);
      this.entityData.set(DATA_PART_NUMBER, this.partNumber);
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FALL)) {
         return false;
      } else {
         return this.parentOmukade != null && this.parentOmukade.isAlive() ? this.parentOmukade.hurtServer(serverLevel, source, amount * 0.5F) : super.hurtServer(serverLevel, source, amount);
      }
   }

   public boolean isInvulnerableTo(ServerLevel serverLevel, DamageSource source) {
      return source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FALL) || super.isInvulnerableTo(serverLevel, source);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected SoundEvent getDeathSound() {
      return null;
   }

   public void setParentOmukade(OmukadeEntity parent) {
      this.parentOmukade = parent;
      this.entityData.set(DATA_PARENT_ID, parent.getId());
   }

   public int getPartNumber() {
      return this.partNumber;
   }
}
