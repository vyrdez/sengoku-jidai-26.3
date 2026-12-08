package com.shioh.sengoku.entity;

import net.minecraft.server.level.ServerLevel;
import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.CircleStrafeGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.util.MoonPhaseSpawnUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SarugamiEntity extends Monster implements SengokuBlockingPoseEntity, SengokuWindupPoseEntity {
   private static final EntityDataAccessor<Boolean> DATA_BLOCKING = SynchedEntityData.defineId(SarugamiEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_WINDUP_POSE = SynchedEntityData.defineId(SarugamiEntity.class, EntityDataSerializers.BOOLEAN);

   public SarugamiEntity(EntityType<? extends SarugamiEntity> type, Level level) {
      super(type, level);
      this.xpReward = 7;
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_BLOCKING, false);
      builder.define(DATA_WINDUP_POSE, false);
   }

   @Override
   public void sengoku$setBlockingPose(boolean blocking) {
      try {
         this.entityData.set(DATA_BLOCKING, blocking);
      } catch (Throwable var3) {
      }
   }

   @Override
   public boolean sengoku$isBlockingPose() {
      try {
         return (Boolean)this.entityData.get(DATA_BLOCKING);
      } catch (Throwable ignored) {
         return false;
      }
   }

   @Override
   public void sengoku$setWindupPose(boolean windingUp) {
      try {
         this.entityData.set(DATA_WINDUP_POSE, windingUp);
      } catch (Throwable var3) {
      }
   }

   @Override
   public boolean sengoku$isWindupPose() {
      try {
         return (Boolean)this.entityData.get(DATA_WINDUP_POSE);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setAggressive(boolean aggressive) {
      super.setAggressive(this.hasWeaponInHand() && aggressive);
   }

   public static boolean checkSarugamiSpawnRules(
      EntityType<SarugamiEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      if (spawnType == EntitySpawnReason.NATURAL && !MoonPhaseSpawnUtil.allowedByMoonPhase(level, pos, random)) {
         return false;
      }

      if (level instanceof ServerLevelAccessor serverLevel) {
         if (!Monster.isDarkEnoughToSpawn(serverLevel, pos, random)) {
            return false;
         }
      } else {
         try {
            if (level.getBrightness(LightLayer.BLOCK, pos) > 7) {
               return false;
            }
         } catch (Exception var9) {
         }
      }

      BlockPos groundPos = pos.below();
      BlockState groundState = level.getBlockState(groundPos);
      if (groundState.isAir()) {
         return false;
      } else if (!groundState.getFluidState().isEmpty()) {
         return false;
      } else if (groundState.getCollisionShape(level, groundPos).isEmpty()) {
         return false;
      } else {
         TagKey<Block> requiredTag = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "sarugami_spawnable_on"));
         if (!groundState.is(requiredTag)) {
            return false;
         } else {
            return level instanceof ServerLevelAccessor serverLevel
               ? Monster.checkMonsterSpawnRules(type, serverLevel, spawnType, pos, random)
               : checkMobSpawnRules(type, level, spawnType, pos, random);
         }
      }
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 18.0)
         .add(Attributes.MOVEMENT_SPEED, 0.26)
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.FOLLOW_RANGE, 24.0);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new WeaponBlockGoal(this));
      this.goalSelector.addGoal(2, new AdvancedMeleeAttackGoal(this, 1.0, false) {
         @Override
         public boolean canUse() {
            return SarugamiEntity.this.hasWeaponInHand() && super.canUse();
         }

         @Override
         public boolean canContinueToUse() {
            return SarugamiEntity.this.hasWeaponInHand() && super.canContinueToUse();
         }
      });
      this.goalSelector.addGoal(3, new CircleStrafeGoal(this) {
         @Override
         public boolean canUse() {
            return SarugamiEntity.this.hasWeaponInHand() && super.canUse();
         }

         @Override
         public boolean canContinueToUse() {
            return SarugamiEntity.this.hasWeaponInHand() && super.canContinueToUse();
         }
      });
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.2, true));
      this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Pillager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Vindicator.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Evoker.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, KobayakawaAshigaruEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, KobayakawaSamuraiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, KobayakawaSoheiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, TakedaAshigaruEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, TakedaSamuraiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, TakedaSoheiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SatomiAshigaruEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SatomiSamuraiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SatomiSoheiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, BanditEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, RoninEntity.class, true));
   }

   private boolean hasWeaponInHand() {
      return !this.getMainHandItem().isEmpty();
   }

   public void aiStep() {
      if (!this.level().isClientSide() && this.isAlive() && this.level().isBrightOutside() && this.level().canSeeSky(this.blockPosition()) && !this.level().isRaining()) {
         this.igniteForSeconds(8.0F);
      }

      super.aiStep();
   }

   protected SoundEvent getAmbientSound() {
      return SoundRegistry.SARUGAMI_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundRegistry.SARUGAMI_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.SARUGAMI_DEATH;
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      if (WeaponBlockGoal.isCurrentlyBlocking(this)) {
         this.playSound(amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         WeaponBlockGoal.spawnBlockFeedbackParticles(this, amount);
         Entity attacker = source.getEntity();
         if (!this.level().isClientSide() && attacker instanceof LivingEntity livingAttacker) {
            Vec3 dir = this.position().subtract(livingAttacker.position()).normalize();
            this.setDeltaMovement(this.getDeltaMovement().add(dir.scale(0.25)));
            this.syncVelocity = true;
         }

         try {
            if (attacker instanceof LivingEntity) {
               this.setTarget((LivingEntity)attacker);
               this.setAggressive(true);
            }
         } catch (Throwable var7) {
         }

         try {
            WeaponBlockGoal.onSuccessfulBlock(this, attacker instanceof LivingEntity ? (LivingEntity)attacker : null);
         } catch (Throwable var6) {
         }

         return false;
      } else {
         return super.hurtServer(serverLevel, source, amount);
      }
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      if (random.nextFloat() < 0.2F) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
         this.setDropChance(EquipmentSlot.MAINHAND, 0.05F);
      } else {
         this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
         this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      }
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData) {
      spawnData = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
      this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
      if (spawnType == EntitySpawnReason.NATURAL || spawnType == EntitySpawnReason.CHUNK_GENERATION || spawnType == EntitySpawnReason.STRUCTURE) {
         MutableBlockPos cursor = this.blockPosition().mutable().move(0, -1, 0);

         for (int steps = 0; steps < 12 && level.getBlockState(cursor).isAir(); steps++) {
            cursor.move(0, -1, 0);
         }

         BlockState ground = level.getBlockState(cursor);
         if (ground.isSolid() && !ground.getFluidState().is(FluidTags.LAVA)) {
            this.teleportTo(cursor.getX() + 0.5, cursor.getY() + 1, cursor.getZ() + 0.5);
         }
      }

      return spawnData;
   }
}
