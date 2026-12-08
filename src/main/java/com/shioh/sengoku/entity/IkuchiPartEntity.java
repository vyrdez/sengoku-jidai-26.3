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

public class IkuchiPartEntity extends Monster {
   private static final EntityDataAccessor<Integer> DATA_PARENT_ID = SynchedEntityData.defineId(IkuchiPartEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART_NUMBER = SynchedEntityData.defineId(IkuchiPartEntity.class, EntityDataSerializers.INT);
   public static final float SEGMENT_DISTANCE = 2.2F;
   @Nullable
   private IkuchiEntity parentIkuchi;
   private int partNumber = 1;

   public IkuchiPartEntity(EntityType<? extends IkuchiPartEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPersistenceRequired();
      this.setNoAi(true);
   }

   public IkuchiPartEntity(EntityType<? extends IkuchiPartEntity> type, Level level, IkuchiEntity parent, int partNumber) {
      this(type, level);
      this.parentIkuchi = parent;
      this.partNumber = partNumber;
      this.entityData.set(DATA_PARENT_ID, parent.getId());
      this.entityData.set(DATA_PART_NUMBER, partNumber);
      Vec3 behind = parent.getLookAngle().normalize().scale(-2.2F * partNumber);
      this.setPos(parent.getX() + behind.x, parent.getY(), parent.getZ() + behind.z);
      this.setYRot(parent.getYRot());
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_PARENT_ID, -1);
      builder.define(DATA_PART_NUMBER, 1);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.FOLLOW_RANGE, 0.0);
   }

   protected void registerGoals() {
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canCollideWith(Entity other) {
      return false;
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
      if (this.parentIkuchi != null && this.parentIkuchi.isAlive()) {
         return true;
      } else {
         int parentId = (Integer)this.entityData.get(DATA_PARENT_ID);
         if (parentId >= 0
            && this.level() instanceof ServerLevel serverLevel
            && serverLevel.getEntity(parentId) instanceof IkuchiEntity ikuchi
            && ikuchi.isAlive()) {
            this.parentIkuchi = ikuchi;
            return true;
         } else {
            return false;
         }
      }
   }

   private void followSegment() {
      if (this.parentIkuchi != null) {
         int index = Math.max(1, (Integer)this.entityData.get(DATA_PART_NUMBER));
         Entity lead = this.resolveLeadEntity(index);
         if (lead != null) {
            Vec3 leadEye = lead.getEyePosition();
            Vec3 currentEye = this.getEyePosition();
            Vec3 eyeToLead = leadEye.subtract(currentEye);
            Vec3 targetLook = eyeToLead.lengthSqr() >= 1.0E-6 ? eyeToLead.normalize() : Vec3.directionFromRotation(lead.getXRot(), lead.getYRot());
            Vec3 currentLook = Vec3.directionFromRotation(this.getXRot(), this.getYRot()).normalize();
            double tailFactor = Mth.clamp((index - 1.0) / 11.0, 0.0, 1.0);
            double dot = Mth.clamp(currentLook.dot(targetLook), -1.0, 1.0);
            float angularError = (float)Math.toDegrees(Math.acos(dot));
            float maxStep = Mth.clamp((float)Mth.lerp(tailFactor, 18.0, 6.0) + angularError * 0.4F, 6.0F, 60.0F);
            Vec3 smoothedLook = rotateTowards(currentLook, targetLook, maxStep);
            double horiz = Math.sqrt(smoothedLook.x * smoothedLook.x + smoothedLook.z * smoothedLook.z);
            float newYaw = (float)(Mth.atan2(smoothedLook.z, smoothedLook.x) * (180.0 / Math.PI)) - 90.0F;
            float newPitch = (float)(-Mth.atan2(smoothedLook.y, horiz) * (180.0 / Math.PI));
            newPitch = Mth.clamp(newPitch, -89.9F, 89.9F);
            Vec3 newEye = leadEye.subtract(smoothedLook.scale(2.2F));
            double eyeH = this.getEyeHeight(this.getPose());
            Vec3 newFeet = newEye.subtract(0.0, eyeH, 0.0);
            this.setPos(newFeet.x, newFeet.y, newFeet.z);
            this.setYRot(newYaw);
            this.yBodyRot = newYaw;
            this.setYHeadRot(newYaw);
            this.setXRot(newPitch);
         }
      }
   }

   @Nullable
   private Entity resolveLeadEntity(int index) {
      if (index <= 1) {
         return this.parentIkuchi;
      } else if (this.level() instanceof ServerLevel serverLevel) {
         int previousId = this.parentIkuchi.getPartId(index - 1);
         Entity previous = previousId >= 0 ? serverLevel.getEntity(previousId) : null;
         return (Entity)(previous != null ? previous : this.parentIkuchi);
      } else {
         return this.parentIkuchi;
      }
   }

   private static Vec3 rotateTowards(Vec3 from, Vec3 to, float maxDegrees) {
      Vec3 fromN = from.lengthSqr() > 1.0E-8 ? from.normalize() : new Vec3(0.0, 0.0, 1.0);
      Vec3 toN = to.lengthSqr() > 1.0E-8 ? to.normalize() : fromN;
      double dot = Mth.clamp(fromN.dot(toN), -1.0, 1.0);
      if (dot >= 0.999999) {
         return toN;
      }

      double angle = Math.acos(dot);
      double maxRad = Math.toRadians(maxDegrees);
      if (angle <= maxRad) {
         return toN;
      }

      double t = maxRad / angle;
      double sinAngle = Math.sin(angle);
      if (sinAngle < 1.0E-8) {
         return toN;
      }

      double wFrom = Math.sin((1.0 - t) * angle) / sinAngle;
      double wTo = Math.sin(t * angle) / sinAngle;
      Vec3 blended = fromN.scale(wFrom).add(toN.scale(wTo));
      return blended.lengthSqr() > 1.0E-8 ? blended.normalize() : toN;
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FALL)) {
         return false;
      } else {
         return this.parentIkuchi != null && this.parentIkuchi.isAlive() ? this.parentIkuchi.hurtServer(serverLevel, source, amount * 0.5F) : super.hurtServer(serverLevel, source, amount);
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

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource s) {
      return null;
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("ParentId", this.parentIkuchi != null ? this.parentIkuchi.getId() : (Integer)this.entityData.get(DATA_PARENT_ID));
      tag.putInt("PartNumber", this.partNumber);
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(DATA_PARENT_ID, tag.getIntOr("ParentId", 0));
      this.partNumber = tag.getIntOr("PartNumber", 0);
      this.entityData.set(DATA_PART_NUMBER, this.partNumber);
   }

   public void setParentIkuchi(IkuchiEntity parent) {
      this.parentIkuchi = parent;
      this.entityData.set(DATA_PARENT_ID, parent.getId());
   }

   public int getPartNumber() {
      return this.partNumber;
   }
}
