package com.shioh.sengoku.entity;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.entity.ai.ShinobiLordCombatGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.init.SeigunItemReg;
import com.shioh.sengoku.registry.SoundRegistry;
import java.util.EnumSet;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class ShinobiLordEntity extends AbstractIllager implements SengokuBlockingPoseEntity {
   private static final EntityDataAccessor<Boolean> DATA_WINDING_UP = SynchedEntityData.defineId(ShinobiLordEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_WINDUP_TICKS = SynchedEntityData.defineId(ShinobiLordEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_ACTIVE = SynchedEntityData.defineId(ShinobiLordEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_BLOCKING = SynchedEntityData.defineId(ShinobiLordEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int AMBIENT_SOUND_INTERVAL = 3600;
   private static final int AGGRO_VOICE_COOLDOWN_TICKS = 200;
   private static final double ACTIVATION_RANGE = 5.0;
   private int lastAggroVoiceTick = -200;
   private boolean active = false;
   private boolean phaseTwoSummonTriggered = false;

   public ShinobiLordEntity(EntityType<? extends ShinobiLordEntity> type, Level level) {
      super(type, level);
      this.xpReward = 5;
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_WINDING_UP, false);
      builder.define(DATA_WINDUP_TICKS, 0);
      builder.define(DATA_ACTIVE, false);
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

   public void sengoku$setElite(boolean elite) {
      if (elite) {
         AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(60.0);
            this.setHealth(this.getMaxHealth());
         }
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
      this.goalSelector.addGoal(1, new ShinobiLordEntity.DormantGoal());
      this.goalSelector.addGoal(2, new WeaponBlockGoal(this));
      this.goalSelector.addGoal(3, new ShinobiLordCombatGoal(this));
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.targetSelector
         .addGoal(
            4,
            new NearestAttackableTargetGoal(
               this,
               Mob.class,
               10,
               true,
               false,
               (entity, serverLevel) -> {
                  EntityType<?> type = entity.getType();
                  return type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "takeda_clan")))
                     || type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "satomi_clan")))
                     || type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "kobayakawa_clan")));
               }
            )
         );
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.35)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.ATTACK_DAMAGE, 1.5)
         .add(Attributes.ARMOR, 2.0);
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
   }

   private void applyAdvancementWeaponProgression(ServerLevelAccessor level) {
      try {
         if (!(level instanceof ServerLevel serverLevel)) {
            return;
         }

         BlockPos pos = this.blockPosition();

         for (ServerPlayer player : serverLevel.players()) {
            try {
               if (player.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) <= 4096.0 && this.hasMineDiamondAdvancement(player)) {
                  this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
                  return;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }
   }

   public void applyRaidBuffs(ServerLevel level, int wave, boolean unusedFalse) {
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), level.getCurrentDifficultyAt(this.blockPosition()));
   }

   private boolean hasMineDiamondAdvancement(ServerPlayer serverPlayer) {
      try {
         Identifier advancementId = Identifier.fromNamespaceAndPath("minecraft", "story/mine_diamond");
         PlayerAdvancements advancements = serverPlayer.getAdvancements();
         AdvancementProgress progress = advancements.getOrStartProgress(serverPlayer.level().getServer().getAdvancements().get(advancementId));
         return progress != null && progress.isDone();
      } catch (Throwable ignored) {
         return false;
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.ILLUSIONER_AMBIENT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.ILLUSIONER_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.ILLUSIONER_HURT;
   }

   public SoundEvent getCelebrateSound() {
      return SoundRegistry.RONIN_CELEBRATE;
   }

   public void playAmbientSound() {
      try {
         if (this.random.nextInt(3600) == 0) {
            super.playAmbientSound();
         }
      } catch (Throwable var2) {
      }
   }

   public void setAggressive(boolean aggressive) {
      boolean wasAggressive = this.isAggressive();
      super.setAggressive(aggressive);
      if (!this.level().isClientSide() && aggressive && !wasAggressive && this.tickCount - this.lastAggroVoiceTick >= 200) {
         try {
            this.playSound(SoundEvents.ILLUSIONER_AMBIENT, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
            this.lastAggroVoiceTick = this.tickCount;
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

   public boolean isPhaseTwo() {
      try {
         return this.getHealth() <= this.getMaxHealth() * 0.5F;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private void summonPhaseTwoPhantoms() {
      if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
         LivingEntity var15 = this.getTarget();

         for (int i = 0; i < 2; i++) {
            try {
               Phantom phantom = (Phantom)EntityTypes.PHANTOM.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
               if (phantom != null) {
                  double angle = i * Math.PI;
                  double spawnX = this.getX() + Math.cos(angle) * 2.5;
                  double spawnY = this.getY() + 4.0;
                  double spawnZ = this.getZ() + Math.sin(angle) * 2.5;
                  phantom.snapTo(spawnX, spawnY, spawnZ, this.getYRot(), 0.0F);
                  if (var15 != null && var15.isAlive()) {
                     phantom.setTarget(var15);
                  }

                  serverLevel.addFreshEntity(phantom);
               }
            } catch (Throwable var14) {
            }
         }

         try {
            serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.1, this.getZ(), 45, 1.2, 0.6, 1.2, 0.03);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.2F, 0.8F);
         } catch (Throwable var13) {
         }
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         if (this.isPhaseTwo() && !this.phaseTwoSummonTriggered) {
            this.phaseTwoSummonTriggered = true;
            this.summonPhaseTwoPhantoms();
         }

         if (!this.active) {
            try {
               this.setAggressive(false);
               this.getNavigation().stop();
               if (this.getTarget() != null) {
                  this.setTarget(null);
               }
            } catch (Throwable var4) {
            }

            try {
               Player player = this.level().getNearestPlayer(this, 5.0);
               if (player != null && player.isAlive() && !player.isCreative() && !player.isSpectator()) {
                  this.setTarget(player);
                  this.setActive(true);
               }
            } catch (Throwable var3) {
            }
         } else {
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive()) {
               LivingEntity lastAttacker = this.getLastHurtByMob();
               if (lastAttacker != null && lastAttacker.isAlive()) {
                  this.setTarget(lastAttacker);
               }
            }
         }
      }
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      Entity attacker = source.getEntity();

      try {
         if (attacker instanceof Projectile projectile) {
            Entity owner = projectile.getOwner();
            if (owner != null) {
               attacker = owner;
            }
         }
      } catch (Throwable var9) {
      }

      if (WeaponBlockGoal.isCurrentlyBlocking(this)) {
         this.playSound(amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         WeaponBlockGoal.spawnBlockFeedbackParticles(this, amount);
         if (!this.level().isClientSide() && attacker instanceof LivingEntity livingAttacker) {
            Vec3 dir = this.position().subtract(livingAttacker.position()).normalize();
            this.setDeltaMovement(this.getDeltaMovement().add(dir.scale(0.25)));
            this.syncVelocity = true;
         }

         try {
            if (attacker instanceof LivingEntity) {
               this.setActive(true);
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
         boolean hurt = super.hurtServer(serverLevel, source, amount);
         if (!hurt) {
            return false;
         }

         try {
            this.setActive(true);
            if (attacker instanceof LivingEntity livingAttacker) {
               this.setTarget(livingAttacker);
               this.setLastHurtByMob(livingAttacker);
            }
         } catch (Throwable var8) {
         }

         return true;
      }
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      this.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
      boolean result = super.doHurtTarget(serverLevel, target);
      if (!this.level().isClientSide() && result && target instanceof LivingEntity living) {
         try {
            this.setActive(true);
         } catch (Throwable var8) {
         }

         if (living.isUsingItem()) {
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
      }

      return result;
   }

   private void setActive(boolean flag) {
      if (this.active != flag) {
         this.active = flag;

         try {
            this.entityData.set(DATA_ACTIVE, flag);
         } catch (Throwable var6) {
         }

         if (!flag) {
            try {
               this.getNavigation().stop();
            } catch (Throwable var5) {
            }

            try {
               this.setTarget(null);
            } catch (Throwable var4) {
            }

            try {
               this.setAggressive(false);
            } catch (Throwable var3) {
            }
         }
      }
   }

   public boolean isActive() {
      try {
         return this.level() != null && this.level().isClientSide() ? (Boolean)this.entityData.get(DATA_ACTIVE) : this.active;
      } catch (Throwable ignored) {
         return this.active;
      }
   }

   protected void addAdditionalSaveData(ValueOutput compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("SengokuActive", this.active);
   }

   protected void readAdditionalSaveData(ValueInput compound) {
      super.readAdditionalSaveData(compound);
      this.setActive(compound.getBooleanOr("SengokuActive", false));
   }

   protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
      try {
         this.spawnAtLocation(level, new ItemStack(SeigunItemReg.RYOSHIN_UPGRADE_SMITHING_TEMPLATE));
      } catch (Throwable var5) {
      }
   }

   private class DormantGoal extends Goal {
      public DormantGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         return !ShinobiLordEntity.this.active && ShinobiLordEntity.this.isAlive();
      }

      public void start() {
         try {
            ShinobiLordEntity.this.getNavigation().stop();
         } catch (Throwable var2) {
         }
      }

      public void tick() {
         try {
            ShinobiLordEntity.this.getNavigation().stop();
            if (!ShinobiLordEntity.this.level().isClientSide()) {
               Player player = ShinobiLordEntity.this.level().getNearestPlayer(ShinobiLordEntity.this, 5.0);
               if (player != null && player.isAlive() && !player.isCreative() && !player.isSpectator()) {
                  ShinobiLordEntity.this.setTarget(player);
                  ShinobiLordEntity.this.setActive(true);
               }
            }
         } catch (Throwable var2) {
         }
      }
   }
}
