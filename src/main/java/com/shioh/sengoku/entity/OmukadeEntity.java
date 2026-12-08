package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class OmukadeEntity extends Spider {
   public static final int TRAILING_PART_COUNT = 7;
   private static final float STEP_HEIGHT_VALUE = 2.0F;
   private static final EntityDataAccessor<Integer> DATA_PART1_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART2_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART3_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART4_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART5_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART6_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PART7_ID = SynchedEntityData.defineId(OmukadeEntity.class, EntityDataSerializers.INT);
   private boolean partsSpawned = false;
   private int stepHeightApplyTimer = 0;

   public OmukadeEntity(EntityType<? extends OmukadeEntity> type, Level level) {
      super(type, level);
      this.xpReward = 10;

      try {
         Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
         stepHeightField.setAccessible(true);
         stepHeightField.setFloat(this, 2.0F);
      } catch (Exception var4) {
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundRegistry.OMUKADE_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.OMUKADE_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.OMUKADE_DEATH;
   }

   protected boolean isSunBurnTick() {
      return false;
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_PART1_ID, -1);
      builder.define(DATA_PART2_ID, -1);
      builder.define(DATA_PART3_ID, -1);
      builder.define(DATA_PART4_ID, -1);
      builder.define(DATA_PART5_ID, -1);
      builder.define(DATA_PART6_ID, -1);
      builder.define(DATA_PART7_ID, -1);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Spider.createAttributes()
         .add(Attributes.MAX_HEALTH, 50.0)
         .add(Attributes.MOVEMENT_SPEED, 0.35)
         .add(Attributes.ATTACK_DAMAGE, 8.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
         .add(Attributes.STEP_HEIGHT, 2.0);
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      boolean hit = super.doHurtTarget(serverLevel, target);
      if (hit && target instanceof LivingEntity living) {
         int poisonDuration = switch (this.level().getDifficulty()) {
            case EASY -> 60;
            case NORMAL -> 120;
            case HARD -> 200;
            default -> 0;
         };
         if (poisonDuration > 0) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, poisonDuration, 0), this);
         }
      }

      return hit;
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      if (source.getDirectEntity() instanceof LlamaSpit) {
         amount *= 12.0F;
      }

      return super.hurtServer(serverLevel, source, amount);
   }

   public void tick() {
      super.tick();

      Vec3 movement = this.getDeltaMovement();
      double horizSpeedSq = movement.x * movement.x + movement.z * movement.z;
      if (horizSpeedSq > 1.0E-4) {
         float targetYaw = (float)Math.toDegrees(Math.atan2(-movement.x, movement.z));
         float diff = Mth.wrapDegrees(targetYaw - this.getYRot());
         float corrected = this.getYRot() + diff * 0.08F;
         this.setYRot(corrected);
         this.yBodyRot = corrected;
         this.setYHeadRot(corrected);
      }

      this.fallDistance = 0.0F;
      if (!this.level().isClientSide()
         && this.level() instanceof ServerLevel serverLevel
         && (!this.partsSpawned || this.tickCount <= 2 || this.tickCount % 200 == 0)) {
         this.ensureParts(serverLevel);
      }
   }

   private void ensureParts(ServerLevel serverLevel) {
      boolean allValid = true;

      for (int i = 1; i <= 7; i++) {
         if (getPartEntity(serverLevel, this.getPartId(i)) == null) {
            allValid = false;
            break;
         }
      }

      if (allValid) {
         this.partsSpawned = true;
      } else {
         for (int i = 1; i <= 7; i++) {
            discardExistingPart(serverLevel, this.getPartId(i));
            this.setPartId(i, -1);
         }

         Entity lead = this;

         for (int i = 1; i <= 7; i++) {
            OmukadePartEntity part = i == 7
               ? new OmukadeEndEntity(ModEntities.OMUKADE_END, this.level(), this, i)
               : new OmukadePartEntity(ModEntities.OMUKADE_PART, this.level(), this, i);
            placePartBehind(lead, part, 1.05);
            serverLevel.addFreshEntity(part);
            this.setPartId(i, part.getId());
            lead = part;
         }

         this.partsSpawned = true;
      }
   }

   private static void placePartBehind(Entity lead, OmukadePartEntity part, double distance) {
      Vec3 dir = lead.getLookAngle().normalize();
      if (dir.lengthSqr() < 1.0E-4) {
         dir = Vec3.directionFromRotation(0.0F, lead.getYRot());
      }

      Vec3 pos = lead.position().subtract(dir.scale(distance));
      part.setPos(pos.x, pos.y, pos.z);
      part.setYRot(lead.getYRot());
   }

   private static OmukadePartEntity getPartEntity(ServerLevel level, int id) {
      if (id < 0) {
         return null;
      } else {
         return level.getEntity(id) instanceof OmukadePartEntity part && part.isAlive() ? part : null;
      }
   }

   private static void discardExistingPart(ServerLevel level, int id) {
      if (id >= 0) {
         Entity e = level.getEntity(id);
         if (e instanceof OmukadePartEntity) {
            e.discard();
         }
      }
   }

   private void maintainStepHeight() {
      if (this.stepHeightApplyTimer <= 0) {
         try {
            Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
            stepHeightField.setAccessible(true);
            float current = stepHeightField.getFloat(this);
            if (Float.compare(current, 2.0F) != 0) {
               stepHeightField.setFloat(this, 2.0F);
            }
         } catch (Exception var3) {
         }

         this.stepHeightApplyTimer = 40;
      } else {
         this.stepHeightApplyTimer--;
      }
   }

   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
         for (int i = 1; i <= 7; i++) {
            int partId = this.getPartId(i);
            if (partId != this.getId()) {
               discardExistingPart(serverLevel, partId);
            }
         }
      }

      super.remove(reason);
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      int[] ids = new int[7];

      for (int i = 0; i < 7; i++) {
         ids[i] = this.getPartId(i + 1);
      }

      tag.putIntArray("PartIds", ids);
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      tag.getIntArray("PartIds").ifPresentOrElse(ids -> {
         for (int i = 1; i <= 7; i++) {
            this.setPartId(i, i <= ids.length ? ids[i - 1] : -1);
         }
      }, () -> {
         this.setPartId(1, tag.getIntOr("Part1Id", -1));
         this.setPartId(2, tag.getIntOr("Part2Id", -1));
         this.setPartId(3, tag.getIntOr("Part3Id", -1));

         for (int i = 4; i <= 7; i++) {
            this.setPartId(i, -1);
         }
      });
   }

   public int getPartId(int index) {
      return switch (index) {
         case 1 -> this.entityData.get(DATA_PART1_ID);
         case 2 -> this.entityData.get(DATA_PART2_ID);
         case 3 -> this.entityData.get(DATA_PART3_ID);
         case 4 -> this.entityData.get(DATA_PART4_ID);
         case 5 -> this.entityData.get(DATA_PART5_ID);
         case 6 -> this.entityData.get(DATA_PART6_ID);
         case 7 -> this.entityData.get(DATA_PART7_ID);
         default -> -1;
      };
   }

   private void setPartId(int index, int id) {
      switch (index) {
         case 1:
            this.entityData.set(DATA_PART1_ID, id);
            break;
         case 2:
            this.entityData.set(DATA_PART2_ID, id);
            break;
         case 3:
            this.entityData.set(DATA_PART3_ID, id);
            break;
         case 4:
            this.entityData.set(DATA_PART4_ID, id);
            break;
         case 5:
            this.entityData.set(DATA_PART5_ID, id);
            break;
         case 6:
            this.entityData.set(DATA_PART6_ID, id);
            break;
         case 7:
            this.entityData.set(DATA_PART7_ID, id);
      }
   }
}
