package com.shioh.sengoku.entity;

import com.shioh.sengoku.entity.ai.BanditBowAttackGoal;
import com.shioh.sengoku.entity.ai.BanditMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.PatrolCautiousEngagementGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.struct.WeaponType;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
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
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class BanditEntity extends AbstractIllager implements RangedAttackMob {
   public BanditEntity(EntityType<? extends BanditEntity> type, Level level) {
      super(type, level);
      this.xpReward = 5;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PatrolCautiousEngagementGoal(this));
      this.goalSelector.addGoal(2, new BanditBowAttackGoal(this, 1.0, 20, 15.0F));
      this.goalSelector.addGoal(3, new BanditMeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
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

   public static Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.35)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.MAX_HEALTH, 12.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.ARMOR, 2.0);
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      if (random.nextBoolean()) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
      } else {
         this.equipMeleeWeapon(random);
      }

      if (random.nextFloat() < 0.3F) {
         this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
      }

      if (random.nextFloat() < 0.5F) {
         this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
      }
   }

   private void equipMeleeWeapon(RandomSource random) {
      WeaponType[] banditWeapons = new WeaponType[]{WeaponType.YARI, WeaponType.NAGINATA, WeaponType.KANABO, WeaponType.TANTO};
      WeaponType chosenType = banditWeapons[random.nextInt(banditWeapons.length)];
      List<Item> weapons = WeaponRegistry.getItemsByType(chosenType);
      if (!weapons.isEmpty()) {
         List<Item> woodWeapons = WeaponRegistry.getItemsByMaterial(Tiers.WOOD);
         Item availableWeapon = weapons.stream().filter(weapon -> woodWeapons.contains(weapon)).findFirst().orElse(null);
         if (availableWeapon != null) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(availableWeapon));
         }
      }
   }

   public boolean hasRangedWeapon() {
      return this.getMainHandItem().getItem() == Items.BOW;
   }

   public boolean hasMeleeWeapon() {
      return this.isMeleeWeapon(this.getMainHandItem());
   }

   public boolean isMeleeWeapon(ItemStack stack) {
      for (WeaponType type : WeaponType.values()) {
         if (WeaponRegistry.getItemsByType(type).stream().anyMatch(weapon -> weapon == stack.getItem())) {
            return true;
         }
      }

      return false;
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      ItemStack bow = this.getMainHandItem();
      if (bow.getItem() == Items.BOW) {
         Arrow arrow = new Arrow(this.level(), this, Items.ARROW.getDefaultInstance(), null);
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
      return SoundEvents.PILLAGER_AMBIENT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.PILLAGER_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.PILLAGER_HURT;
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
            this.playSound(SoundRegistry.BANDIT_AMBIENT_AGGRO, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
         } catch (Throwable var4) {
         }
      }
   }

   public IllagerArmPose getArmPose() {
      try {
         if (WeaponBlockGoal.isCurrentlyBlocking(this)) {
            return IllagerArmPose.ATTACKING;
         }
      } catch (Throwable var2) {
      }

      if (this.isUsingItem() && this.hasRangedWeapon()) {
         return IllagerArmPose.BOW_AND_ARROW;
      } else if (this.hasRangedWeapon()) {
         return IllagerArmPose.CROSSBOW_HOLD;
      } else {
         return this.isAggressive() && this.hasMeleeWeapon() ? IllagerArmPose.ATTACKING : IllagerArmPose.NEUTRAL;
      }
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
      this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), difficulty);
      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public boolean canFireProjectileWeapon(ProjectileWeaponItem weapon) {
      return weapon == Items.BOW;
   }

   public void applyRaidBuffs(ServerLevel level, int wave, boolean unusedFalse) {
      this.populateDefaultEquipmentEnchantments(level, level.getRandom(), level.getCurrentDifficultyAt(this.blockPosition()));
   }

   public SoundEvent getCelebrateSound() {
      return SoundEvents.PILLAGER_CELEBRATE;
   }
}
