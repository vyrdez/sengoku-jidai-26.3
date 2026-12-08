package com.shioh.sengoku.entity;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import com.shioh.sengoku.ai.ClanHostileTargetGoal;
import com.shioh.sengoku.ai.DefendAlliesTargetGoal;
import com.shioh.sengoku.ai.DefendFromTargetedMonsterGoal;
import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.CircleStrafeGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import java.util.function.Predicate;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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

public class SatomiSamuraiEntity extends Vindicator implements SengokuBlockingPoseEntity, EliteMob {
   private static final EntityDataAccessor<Boolean> DATA_BLOCKING = SynchedEntityData.defineId(SatomiSamuraiEntity.class, EntityDataSerializers.BOOLEAN);
   private static final float SENGOKU_ELITE_SPAWN_CHANCE = 0.1F;
   private static final double SENGOKU_ELITE_MAX_HEALTH = 84.0;
   private static final double SENGOKU_ELITE_ARMOR = 12.0;
   private static final String SENGOKU_ELITE_TAG = "sengoku_elite";
   private boolean sengoku$eliteWeaponInitialized = false;
   private boolean sengoku$elite = false;

   public SatomiSamuraiEntity(EntityType<? extends Vindicator> type, Level level) {
      super(type, level);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, SpawnGroupData spawnGroupData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
      if (this.random.nextBoolean()) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
      } else {
         Item yari = (Item)BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("sengoku", "iron_yari"));
         if (yari != null && yari != Items.AIR) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(yari));
         } else {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
         }
      }

      this.setDropChance(EquipmentSlot.MAINHAND, 0.05F);
      boolean makeElite = this.entityTags().contains("sengoku_elite");
      if (makeElite) {
         this.sengoku$setElite(true);
         this.sengoku$applyEliteWeaponEnchantments();
      }

      return data;
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 64.0).add(Attributes.ARMOR, 8.0);
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Elite", this.getAttributeValue(Attributes.MAX_HEALTH) >= 83.9);
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      if (tag.getBooleanOr("Elite", false)) {
         this.sengoku$setElite(true);
         if (this.getMainHandItem().isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, this.sengoku$createPrimaryWeapon());
         }

         this.sengoku$applyEliteWeaponEnchantments();
      }
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide() && !this.sengoku$eliteWeaponInitialized && this.getAttributeValue(Attributes.MAX_HEALTH) >= 83.9) {
         this.sengoku$eliteWeaponInitialized = true;
         if (this.getMainHandItem().isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, this.sengoku$createPrimaryWeapon());
         }

         this.sengoku$applyEliteWeaponEnchantments();
      }
   }

   private ItemStack sengoku$createPrimaryWeapon() {
      if (this.random.nextBoolean()) {
         return new ItemStack(Items.IRON_SWORD);
      }

      Item yari = (Item)BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("sengoku", "iron_yari"));
      return yari != null && yari != Items.AIR ? new ItemStack(yari) : new ItemStack(Items.IRON_SWORD);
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

   public boolean isAlliedTo(Entity other) {
      if (other == null) {
         return false;
      } else if (other instanceof IronGolem) {
         return true;
      } else if (other instanceof SatomiSamuraiEntity || other instanceof SatomiAshigaruEntity || other instanceof SatomiSoheiEntity) {
         return true;
      } else {
         return other instanceof AbstractIllager ? false : super.isAlliedTo(other);
      }
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new WeaponBlockGoal(this));
      this.goalSelector.addGoal(2, new AdvancedMeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(3, new CircleStrafeGoal(this));
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(1, new DefendAlliesTargetGoal(this, 16.0));
      this.targetSelector.addGoal(2, new DefendFromTargetedMonsterGoal(this, 16.0));
      this.targetSelector.addGoal(2, new ClanHostileTargetGoal(this, "satomi"));
      NearestAttackableTargetGoal<Mob> rivalClansGoal = new NearestAttackableTargetGoal<Mob>(
         this,
         Mob.class,
         10,
         true,
         false,
         (entity, serverLevel) -> {
            EntityType<?> type = entity.getType();
            if (type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "takeda_clan")))) {
               return true;
            } else {
               return type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "kobayakawa_clan")))
                  ? true
                  : type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "outlaws")));
            }
         }
      ) {
         protected double getFollowDistance() {
            return 64.0;
         }
      };
      this.targetSelector.addGoal(4, rivalClansGoal);
      NearestAttackableTargetGoal<Pillager> pillagerGoal = new NearestAttackableTargetGoal<Pillager>(
         this, Pillager.class, 10, true, false, (target, serverLevel) -> !(target instanceof SatomiAshigaruEntity)
      ) {
         protected double getFollowDistance() {
            return 64.0;
         }
      };
      this.targetSelector.addGoal(4, pillagerGoal);
      NearestAttackableTargetGoal<Vindicator> vindicatorGoal = new NearestAttackableTargetGoal<Vindicator>(
         this, Vindicator.class, 10, true, false, (target, serverLevel) -> !(target instanceof SatomiSamuraiEntity)
      ) {
         protected double getFollowDistance() {
            return 64.0;
         }
      };
      this.targetSelector.addGoal(4, vindicatorGoal);
      NearestAttackableTargetGoal<Evoker> evokerGoal = new NearestAttackableTargetGoal<Evoker>(
         this, Evoker.class, 10, true, false, (target, serverLevel) -> !(target instanceof SatomiSoheiEntity)
      ) {
         protected double getFollowDistance() {
            return 64.0;
         }
      };
      this.targetSelector.addGoal(4, evokerGoal);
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

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      if (WeaponBlockGoal.isCurrentlyBlocking(this)) {
         this.playSound(amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         WeaponBlockGoal.spawnBlockFeedbackParticles(this, amount);
         if (!this.level().isClientSide() && source.getEntity() instanceof LivingEntity livingAttacker) {
            Vec3 dir = this.position().subtract(livingAttacker.position()).normalize();
            this.setDeltaMovement(this.getDeltaMovement().add(dir.scale(0.25)));
            this.syncVelocity = true;
         }

         Entity var8 = source.getEntity();

         try {
            if (var8 instanceof LivingEntity) {
               this.setTarget((LivingEntity)var8);
               this.setAggressive(true);
            }
         } catch (Throwable var7) {
         }

         try {
            WeaponBlockGoal.onSuccessfulBlock(this, var8 instanceof LivingEntity ? (LivingEntity)var8 : null);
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

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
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
            maxHealth.setBaseValue(84.0);
            this.setHealth(this.getMaxHealth());
         }
      }
   }

   @Override
   public boolean sengoku$isElite() {
      return this.sengoku$elite;
   }

   public boolean canAttack(LivingEntity target) {
      if (!(target instanceof SatomiSamuraiEntity) && !(target instanceof SatomiAshigaruEntity) && !(target instanceof SatomiSoheiEntity)) {
         return !(target instanceof Player player && (player.isCreative() || player.isSpectator())) ? target.isAlive() : false;
      } else {
         return false;
      }
   }
}
