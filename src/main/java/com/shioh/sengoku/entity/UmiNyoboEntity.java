package com.shioh.sengoku.entity;

import net.minecraft.tags.ItemTags;
import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.BanditBowAttackGoal;
import com.shioh.sengoku.entity.ai.CircleStrafeGoal;
import com.shioh.sengoku.entity.ai.PatrolCautiousEngagementGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class UmiNyoboEntity extends AbstractIllager implements RangedAttackMob, SengokuBlockingPoseEntity {
   private static final EntityDataAccessor<Boolean> DATA_WINDING_UP = SynchedEntityData.defineId(UmiNyoboEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_WINDUP_TICKS = SynchedEntityData.defineId(UmiNyoboEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_BLOCKING = SynchedEntityData.defineId(UmiNyoboEntity.class, EntityDataSerializers.BOOLEAN);

   public UmiNyoboEntity(EntityType<? extends UmiNyoboEntity> type, Level level) {
      super(type, level);
      this.xpReward = 6;
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_WINDING_UP, false);
      builder.define(DATA_WINDUP_TICKS, 0);
      builder.define(DATA_BLOCKING, false);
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

   public void setWindingUp(boolean flag) {
      try {
         this.entityData.set(DATA_WINDING_UP, flag);
      } catch (Throwable var3) {
      }
   }

   public boolean isWindingUp() {
      try {
         return (Boolean)this.entityData.get(DATA_WINDING_UP);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setWindupTicks(int ticks) {
      try {
         this.entityData.set(DATA_WINDUP_TICKS, ticks);
      } catch (Throwable var3) {
      }
   }

   public int getWindupTicks() {
      try {
         return (Integer)this.entityData.get(DATA_WINDUP_TICKS);
      } catch (Throwable ignored) {
         return 0;
      }
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PatrolCautiousEngagementGoal(this));
      this.goalSelector.addGoal(2, new BanditBowAttackGoal(this, 1.0, 20, 15.0F));
      this.goalSelector.addGoal(3, new WeaponBlockGoal(this));
      this.goalSelector.addGoal(4, new AdvancedMeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(4, new CircleStrafeGoal(this));
      this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.33)
         .add(Attributes.FOLLOW_RANGE, 30.0)
         .add(Attributes.MAX_HEALTH, 80.0)
         .add(Attributes.ATTACK_DAMAGE, 8.0)
         .add(Attributes.ARMOR, 4.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      try {
         if (random.nextFloat() < 0.2F) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            return;
         }
      } catch (Throwable var5) {
      }

      try {
         Item naginata = (Item)BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("sengoku", "diamond_naginata"));
         if (naginata != null && naginata != Items.AIR) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(naginata));
            return;
         }
      } catch (Throwable var4) {
      }

      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      ItemStack bow = this.getMainHandItem();
      if (bow.getItem() == Items.BOW) {
         ItemStack tipped = new ItemStack(Items.TIPPED_ARROW);
         Arrow arrow = new Arrow(this.level(), this, tipped, null);
         double deltaX = target.getX() - this.getX();
         double deltaY = target.getY(0.3333333333333333) - arrow.getY();
         double deltaZ = target.getZ() - this.getZ();
         double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         arrow.shoot(deltaX, deltaY + distance * 0.2F, deltaZ, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
         this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(arrow);
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundRegistry.UMI_NYOBO_AMBIENT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.UMI_NYOBO_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.UMI_NYOBO_HURT;
   }

   public void playAmbientSound() {
      try {
         if (this.random.nextInt(1200) == 0) {
            super.playAmbientSound();
         }
      } catch (Throwable var2) {
      }
   }

   public void setAggressive(boolean aggressive) {
      boolean wasAggressive = this.isAggressive();
      super.setAggressive(aggressive);
      if (!this.level().isClientSide() && aggressive && !wasAggressive) {
         try {
            this.playSound(SoundRegistry.UMI_NYOBO_AMBIENT_AGGRO, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
         } catch (Throwable var4) {
         }
      }
   }

   public IllagerArmPose getArmPose() {
      if (this.sengoku$isBlockingPose()) {
         return IllagerArmPose.ATTACKING;
      } else if (this.isUsingItem() && this.hasRangedWeapon()) {
         return IllagerArmPose.BOW_AND_ARROW;
      } else if (this.hasRangedWeapon()) {
         return IllagerArmPose.CROSSBOW_HOLD;
      } else {
         return this.isAggressive() ? IllagerArmPose.ATTACKING : IllagerArmPose.NEUTRAL;
      }
   }

   public boolean hasRangedWeapon() {
      return this.getMainHandItem().getItem() == Items.BOW;
   }

   public boolean isAlliedTo(Entity other) {
      try {
         if (other == null) {
            return false;
         }

         if (other instanceof IronGolem) {
            return true;
         }

         if (other instanceof UmiNyoboEntity) {
            return true;
         }

         if (other instanceof AbstractIllager) {
            return false;
         }
      } catch (Throwable var3) {
      }

      return super.isAlliedTo(other);
   }

   public boolean canAttack(LivingEntity target) {
      if (target instanceof UmiNyoboEntity) {
         return false;
      } else {
         return !(target instanceof Player player && (player.isCreative() || player.isSpectator())) ? target.isAlive() : false;
      }
   }

   public static boolean checkUmiNyoboSpawnRules(
      EntityType<UmiNyoboEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      try {
         BlockPos groundPos = null;
         int MAX_SEARCH_DOWN = 3;

         for (int i = 1; i <= 3; i++) {
            BlockPos candidate = pos.below(i);
            BlockState candidateState = level.getBlockState(candidate);
            if (!candidateState.isAir()) {
               FluidState fs = candidateState.getFluidState();
               if (fs.isEmpty() && !candidateState.getCollisionShape(level, candidate).isEmpty()) {
                  groundPos = candidate;
                  break;
               }
            }
         }

         if (groundPos == null) {
            return false;
         }

         BlockState groundState = level.getBlockState(groundPos);
         if (!groundState.is(Blocks.END_STONE) && !groundState.is(Blocks.END_STONE_BRICKS)) {
            return false;
         }
      } catch (Throwable ignored) {
         return false;
      }

      return Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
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

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      this.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
      boolean result = super.doHurtTarget(serverLevel, target);
      if (!this.level().isClientSide() && result && target instanceof LivingEntity living && living.isUsingItem()) {
         ItemStack stack = living.getUseItem();
         if ((stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS)) || stack.getItem() instanceof TridentItem) {
            Vec3 dir = this.position().subtract(living.position()).normalize();
            this.setDeltaMovement(this.getDeltaMovement().add(dir.scale(0.3)));
            this.syncVelocity = true;

            try {
               WeaponBlockGoal.resetConsecutiveBlocks(this);
            } catch (Throwable var7) {
            }
         }
      }

      return result;
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
      this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), difficulty);
      this.setDropChance(EquipmentSlot.MAINHAND, 0.05F);

      try {
         this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
         this.setDropChance(EquipmentSlot.HEAD, 0.0F);
      } catch (Throwable var6) {
      }

      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public void applyRaidBuffs(ServerLevel level, int wave, boolean unusedFalse) {
      ItemStack weapon = this.getItemBySlot(EquipmentSlot.MAINHAND);
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), level.getCurrentDifficultyAt(this.blockPosition()));
   }

   public SoundEvent getCelebrateSound() {
      return SoundRegistry.UMI_NYOBO_CELEBRATE;
   }
}
