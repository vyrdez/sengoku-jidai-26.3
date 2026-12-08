package com.shioh.sengoku.entity;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.CircleStrafeGoal;
import com.shioh.sengoku.entity.ai.PatrolCautiousEngagementGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RoninEntity extends AbstractIllager implements SengokuBlockingPoseEntity, EliteMob {
   private static final EntityDataAccessor<Boolean> DATA_WINDING_UP = SynchedEntityData.defineId(RoninEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_WINDUP_TICKS = SynchedEntityData.defineId(RoninEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_BLOCKING = SynchedEntityData.defineId(RoninEntity.class, EntityDataSerializers.BOOLEAN);
   private static final double SENGOKU_ELITE_MAX_HEALTH = 60.0;
   private static final String SENGOKU_ELITE_TAG = "sengoku_elite";
   private boolean sengoku$eliteWeaponInitialized = false;
   private boolean sengoku$elite = false;
   private int aggroAmbientCooldown = 0;

   public RoninEntity(EntityType<? extends RoninEntity> type, Level level) {
      super(type, level);
      this.xpReward = 5;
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

   @Override
   public void sengoku$setElite(boolean elite) {
      this.sengoku$elite = elite;
      if (elite) {
         AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(60.0);
            this.setHealth(this.getMaxHealth());
         }
      }
   }

   @Override
   public boolean sengoku$isElite() {
      return this.sengoku$elite;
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
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PatrolCautiousEngagementGoal(this));
      this.goalSelector.addGoal(2, new WeaponBlockGoal(this));
      this.goalSelector.addGoal(3, new AdvancedMeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(4, new CircleStrafeGoal(this));
      this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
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
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.ATTACK_DAMAGE, 1.5)
         .add(Attributes.ARMOR, 2.0);
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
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
                  this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
                  return;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }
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
      return SoundRegistry.RONIN_AMBIENT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.RONIN_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.RONIN_HURT;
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
      if (!this.level().isClientSide() && aggressive && !wasAggressive && this.aggroAmbientCooldown <= 0) {
         try {
            this.playSound(SoundRegistry.RONIN_AMBIENT_AGGRO, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
         } catch (Throwable var4) {
         }

         this.aggroAmbientCooldown = 100;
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
      if (other == null) {
         return false;
      } else if (other instanceof IronGolem) {
         return true;
      } else {
         return other instanceof RoninEntity ? true : super.isAlliedTo(other);
      }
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
      this.applyAdvancementWeaponProgression(level);
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), difficulty);
      boolean makeElite = this.entityTags().contains("sengoku_elite");
      if (makeElite) {
         this.sengoku$setElite(true);
         AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(60.0);
            this.setHealth(this.getMaxHealth());
         }

         this.sengoku$applyEliteWeaponEnchantments();
      }

      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Elite", this.getAttributeValue(Attributes.MAX_HEALTH) >= 59.9);
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      if (tag.getBooleanOr("Elite", false)) {
         this.sengoku$setElite(true);
         AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(60.0);
            this.setHealth(this.getMaxHealth());
         }

         if (this.getMainHandItem().isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
         }

         this.sengoku$applyEliteWeaponEnchantments();
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.aggroAmbientCooldown > 0) {
         this.aggroAmbientCooldown--;
      }

      if (!this.level().isClientSide() && !this.sengoku$eliteWeaponInitialized && this.getAttributeValue(Attributes.MAX_HEALTH) >= 59.9) {
         this.sengoku$eliteWeaponInitialized = true;
         if (this.getMainHandItem().isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
         }

         this.sengoku$applyEliteWeaponEnchantments();
      }
   }

   private void sengoku$applyEliteWeaponEnchantments() {
      try {
         ItemStack weapon = this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (weapon.isEmpty()) {
            return;
         }

         ItemEnchantments current = (ItemEnchantments)weapon.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
         Mutable mutable = new Mutable(current);
         Registry<Enchantment> enchantments = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         enchantments.get(Enchantments.SHARPNESS).ifPresent(h -> mutable.set(h, 3));
         enchantments.get(Enchantments.UNBREAKING).ifPresent(h -> mutable.set(h, 2));
         weapon.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
      } catch (Throwable var5) {
      }
   }

   public void applyRaidBuffs(ServerLevel level, int wave, boolean unusedFalse) {
      ItemStack weapon = this.getItemBySlot(EquipmentSlot.MAINHAND);
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), level.getCurrentDifficultyAt(this.blockPosition()));
   }

   public SoundEvent getCelebrateSound() {
      return SoundRegistry.RONIN_CELEBRATE;
   }
}
