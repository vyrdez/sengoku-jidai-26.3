package com.shioh.sengoku.entity;

import net.minecraft.tags.ItemTags;
import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import com.shioh.sengoku.entity.ai.CircleStrafeGoal;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.init.SeigunItemReg;
import com.shioh.sengoku.registry.SoundRegistry;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class WarlordEntity extends Vindicator implements SengokuBlockingPoseEntity {
   public static final float PHASE_TWO_HEALTH_FRACTION = 0.5F;
   private static final double PHASE_TWO_KNOCKBACK_RADIUS = 3.0;
   private static final double PHASE_TWO_KNOCKBACK_STRENGTH = 3.15;
   private static final double PHASE_TWO_SCALE = 1.3;
   private boolean active = false;
   private boolean phaseTwoBurstTriggered = false;
   private static final EntityDataAccessor<Boolean> DATA_ACTIVE = SynchedEntityData.defineId(WarlordEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_MUSIC_ACTIVE = SynchedEntityData.defineId(WarlordEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_BLOCKING = SynchedEntityData.defineId(WarlordEntity.class, EntityDataSerializers.BOOLEAN);
   private static final double ACTIVATION_RANGE = 5.0;
   private static final double ARMOR_ACTIVATION_RANGE = 3.5;
   private static final double DEACTIVATION_RANGE = 30.0;
   private static final double DEFENSE_RANGE = 3.0;
   private static final int HEAL_INTERVAL_TICKS = 30;
   private static final float HEAL_AMOUNT = 2.0F;
   private int healTimer = 0;

   public WarlordEntity(EntityType<? extends WarlordEntity> type, Level level) {
      super(type, level);

      try {
         this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(KenseiItemReg.DAIMYO_KABUTO));
         this.setDropChance(EquipmentSlot.HEAD, 0.0F);
         this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(KenseiItemReg.DAIMYO_DO));
         this.setDropChance(EquipmentSlot.CHEST, 0.0F);
         this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(KenseiItemReg.DAIMYO_HAIDATE));
         this.setDropChance(EquipmentSlot.LEGS, 0.0F);
         this.setItemSlot(EquipmentSlot.FEET, new ItemStack(KenseiItemReg.DAIMYO_KUSAZURI));
         this.setDropChance(EquipmentSlot.FEET, 0.0F);
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(KenseiItemReg.ODACHI_OF_THE_SHUGODAI));
         this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      } catch (Throwable var4) {
      }
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_ACTIVE, false);
      builder.define(DATA_MUSIC_ACTIVE, false);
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

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.getAvailableGoals().removeIf(goal -> goal.getGoal() instanceof MeleeAttackGoal);
      this.goalSelector.addGoal(0, new WarlordEntity.DormantGoal());
      this.goalSelector.addGoal(1, new WeaponBlockGoal(this));
      this.goalSelector.addGoal(2, new AdvancedMeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(3, new CircleStrafeGoal(this));
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Vindicator.createAttributes()
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.ARMOR, 12.0)
         .add(Attributes.ARMOR_TOUGHNESS, 4.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.65)
         .add(Attributes.SCALE, 1.0);
   }

   private boolean hasFullArmor(Player player) {
      if (player == null) {
         return false;
      }

      try {
         return !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
            && !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
            && !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
            && !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
      } catch (Throwable ignored) {
         return false;
      }
   }

   private LivingEntity resolveCombatTarget() {
      LivingEntity currentTarget = this.getTarget();
      if (currentTarget != null && currentTarget.isAlive()) {
         return currentTarget;
      }

      LivingEntity lastAttacker = this.getLastHurtByMob();
      if (lastAttacker != null && lastAttacker.isAlive()) {
         double distanceSq = this.distanceToSqr(lastAttacker);
         if (distanceSq <= 900.0) {
            return lastAttacker;
         }
      }

      Player nearestPlayer = this.level().getNearestPlayer(this, 30.0);
      return nearestPlayer != null && nearestPlayer.isAlive() && !nearestPlayer.isCreative() && !nearestPlayer.isSpectator() ? nearestPlayer : null;
   }

   private void triggerPhaseTwoShockwave() {
      if (!this.level().isClientSide()) {
         try {
            for (LivingEntity entity : this.level()
               .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0), entityx -> entityx != null && entityx.isAlive() && entityx != this)) {
               try {
                  Vec3 offset = entity.position().subtract(this.position());
                  double horizontalDistanceSq = offset.x * offset.x + offset.z * offset.z;
                  if (horizontalDistanceSq <= 1.0E-4) {
                     double angle = this.getRandom().nextDouble() * (Math.PI * 2);
                     offset = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
                     horizontalDistanceSq = 1.0;
                  }

                  if (!(horizontalDistanceSq > 9.0)) {
                     Vec3 horizontalDirection = new Vec3(offset.x, 0.0, offset.z).normalize();
                     double falloff = 1.0 - Math.sqrt(horizontalDistanceSq) / 3.0;
                     double strength = Math.max(0.45, 3.15 * falloff);
                     entity.push(horizontalDirection.x * strength, 0.32, horizontalDirection.z * strength);
                     entity.syncVelocity = true;
                  }
               } catch (Throwable var13) {
               }
            }

            if (this.level() instanceof ServerLevel serverLevel) {
               serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.8, 0.35, 0.8, 0.02);
               serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.0, 0.0, 0.0, 0.0);
               serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.0, this.getZ(), 14, 0.9, 0.45, 0.9, 0.02);
               serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.8, 0.35, 0.8, 0.02);
               serverLevel.playSound(null, this.blockPosition(), (SoundEvent)SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.1F, 0.7F);
               serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 1.0F, 1.0F);
               serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundRegistry.KENSEI_FINALE, SoundSource.HOSTILE, 1.0F, 1.0F);

               try {
                  if (this.getAttribute(Attributes.SCALE) != null) {
                     this.getAttribute(Attributes.SCALE).setBaseValue(1.3);
                  }
               } catch (Throwable var12) {
               }
            }
         } catch (Throwable var14) {
         }
      }
   }

   private boolean isWarlordWeaponGuarding() {
      if (WeaponBlockGoal.isCurrentlyBlocking(this)) {
         return true;
      } else if (WeaponBlockGoal.isPoiseBroken(this) || WeaponBlockGoal.isStunned(this) || WeaponBlockGoal.isRecentPoiseBreak(this)) {
         return false;
      } else if (!this.isUsingItem()) {
         return false;
      } else {
         ItemStack stack = this.getMainHandItem();
         if (stack != null && !stack.isEmpty()) {
            boolean validGuardWeapon = (stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS))
               || stack.getItem() instanceof TridentItem
               || stack.getItem().toString().toLowerCase().contains("sword")
               || stack.getItem().toString().toLowerCase().contains("yari")
               || stack.getItem().toString().toLowerCase().contains("katana")
               || stack.getItem().toString().toLowerCase().contains("odachi")
               || stack.getItem().toString().toLowerCase().contains("blade");
            return !validGuardWeapon ? false : this.sengoku$isBlockingPose();
         } else {
            return false;
         }
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         boolean phaseTwoNow = this.isPhaseTwo();
         if (phaseTwoNow && !this.phaseTwoBurstTriggered) {
            this.phaseTwoBurstTriggered = true;
            this.triggerPhaseTwoShockwave();
         }

         if (this.active) {
            LivingEntity t = this.resolveCombatTarget();
            boolean poiseInterrupted = WeaponBlockGoal.isPoiseBroken(this) || WeaponBlockGoal.isStunned(this) || WeaponBlockGoal.isRecentPoiseBreak(this);
            if (t == null) {
               if (poiseInterrupted) {
                  try {
                     this.setMusicActive(true);
                  } catch (Throwable var16) {
                  }
               } else {
                  this.setActive(false);
               }
            } else {
               if (this.getTarget() != t) {
                  this.setTarget(t);
               }

               double distSq = this.distanceToSqr(t);
               if (distSq > 900.0) {
                  this.setTarget(null);
                  this.setActive(false);
               } else {
                  try {
                     this.setMusicActive(true);
                  } catch (Throwable var15) {
                  }
               }
            }
         }

         if (!this.active) {
            try {
               List<Monster> hostiles = this.level()
                  .getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(3.0), m -> m != null && m.isAlive() && m != this);
               boolean spawnedParticle = false;

               for (Monster mob : hostiles) {
                  try {
                     if (!mob.isAlliedTo(this)) {
                        boolean hostileToWarlord = false;
                        if (mob.getTarget() == this) {
                           hostileToWarlord = true;
                        }

                        if (!hostileToWarlord && mob.getLastHurtByMob() == this) {
                           hostileToWarlord = true;
                        }

                        if (hostileToWarlord) {
                           mob.hurt(this.damageSources().mobAttack(this), Float.MAX_VALUE);
                           if (!spawnedParticle && this.level() instanceof ServerLevel serverLevel) {
                              double px = mob.getX();
                              double py = mob.getY() + (mob.getBbHeight() > 0.0 ? mob.getBbHeight() / 2.0 : 0.5);
                              double pz = mob.getZ();
                              serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, px, py, pz, 1, 0.0, 0.0, 0.0, 0.0);
                              spawnedParticle = true;
                           }
                        }
                     }
                  } catch (Throwable var14) {
                  }
               }
            } catch (Throwable var17) {
            }

            if (this.isAlive() && this.getHealth() < this.getMaxHealth()) {
               if (this.healTimer-- <= 0) {
                  this.healTimer = 30;
                  this.heal(2.0F);
               }
            } else {
               this.healTimer = 0;
            }
         }
      }
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      try {
         this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(KenseiItemReg.DAIMYO_KABUTO));
         this.setDropChance(EquipmentSlot.HEAD, 0.0F);
         this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(KenseiItemReg.DAIMYO_DO));
         this.setDropChance(EquipmentSlot.CHEST, 0.0F);
         this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(KenseiItemReg.DAIMYO_HAIDATE));
         this.setDropChance(EquipmentSlot.LEGS, 0.0F);
         this.setItemSlot(EquipmentSlot.FEET, new ItemStack(KenseiItemReg.DAIMYO_KUSAZURI));
         this.setDropChance(EquipmentSlot.FEET, 0.0F);
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(KenseiItemReg.ODACHI_OF_THE_SHUGODAI));
         this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      } catch (Throwable var4) {
      }
   }

   protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
      try {
         this.spawnAtLocation(level, new ItemStack(SeigunItemReg.SEIGUN_UPGRADE_SMITHING_TEMPLATE, 1 + this.getRandom().nextInt(2)));
      } catch (Throwable var5) {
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

   protected SoundEvent getAmbientSound() {
      return null;
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, SpawnGroupData spawnGroupData) {
      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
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
      } catch (Throwable var13) {
      }

      if (this.isWarlordWeaponGuarding()) {
         this.playSound(amount >= 6.0F ? SoundRegistry.PARTIAL_PARRY : SoundRegistry.WEAPON_PARRY, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         WeaponBlockGoal.spawnBlockFeedbackParticles(this);
         if (!this.level().isClientSide() && attacker instanceof LivingEntity livingAttacker) {
            Vec3 dir = this.position().subtract(livingAttacker.position()).normalize();
            this.setDeltaMovement(this.getDeltaMovement().add(dir.scale(0.28)));
            this.syncVelocity = true;
         }

         try {
            this.setActive(true);

            try {
               this.setMusicActive(true);
            } catch (Throwable var8) {
            }

            if (attacker instanceof LivingEntity) {
               this.setTarget((LivingEntity)attacker);
               this.setAggressive(true);
            }
         } catch (Throwable var9) {
         }

         try {
            WeaponBlockGoal.onSuccessfulBlock(this, attacker instanceof LivingEntity ? (LivingEntity)attacker : null);
         } catch (Throwable var7) {
         }

         return false;
      } else {
         boolean hurt = super.hurtServer(serverLevel, source, amount);
         if (!hurt) {
            return false;
         }

         try {
            this.setActive(true);

            try {
               this.setMusicActive(true);
            } catch (Throwable var11) {
            }

            if (attacker instanceof LivingEntity livingAttacker) {
               this.setTarget(livingAttacker);

               try {
                  this.setLastHurtByMob(livingAttacker);
               } catch (Throwable var10) {
               }
            }
         } catch (Throwable var12) {
         }

         return true;
      }
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      boolean hit = super.doHurtTarget(serverLevel, target);
      this.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
      if (!this.level().isClientSide() && hit) {
         try {
            this.setMusicActive(true);
         } catch (Throwable var11) {
         }

         if (target instanceof LivingEntity lt) {
            try {
               this.setLastHurtByMob(lt);
            } catch (Throwable var10) {
            }
         }

         if (this.isPhaseTwo() && target instanceof Player player) {
            try {
               ItemStack staggerItem = player.isUsingItem() ? player.getUseItem() : player.getMainHandItem();
               if (!staggerItem.isEmpty()) {
                  player.getCooldowns().addCooldown(staggerItem, 18);
               }
            } catch (Throwable var9) {
            }

            try {
               player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 14, 2, false, false, true));
            } catch (Throwable var8) {
            }
         }

         if (target instanceof LivingEntity living && living.isUsingItem()) {
            ItemStack stack = living.getUseItem();
            if ((stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS)) || stack.getItem() instanceof TridentItem) {
               Vec3 dir = this.position().subtract(living.position()).normalize();
               this.setDeltaMovement(this.getDeltaMovement().add(dir.scale(0.32)));
               this.syncVelocity = true;

               try {
                  WeaponBlockGoal.resetConsecutiveBlocks(this);
               } catch (Throwable var7) {
               }
            }
         }
      }

      return hit;
   }

   private void setActive(boolean flag) {
      if (this.active != flag) {
         this.active = flag;

         try {
            this.entityData.set(DATA_ACTIVE, flag);
         } catch (Throwable var8) {
         }

         if (flag) {
            try {
               this.setMusicActive(true);
            } catch (Throwable var7) {
            }

            try {
               this.playSound(SoundRegistry.WARLORD_COMBAT_ENTER, 1.0F, 0.95F + this.getRandom().nextFloat() * 0.15F);
            } catch (Throwable var6) {
            }
         } else {
            try {
               this.setMusicActive(false);
            } catch (Throwable var5) {
            }

            try {
               this.getNavigation().stop();
            } catch (Throwable var4) {
            }

            try {
               this.setTarget(null);
            } catch (Throwable var3) {
            }
         }
      }
   }

   public void setMusicActive(boolean flag) {
      try {
         if (!this.level().isClientSide()) {
            try {
               this.entityData.set(DATA_MUSIC_ACTIVE, flag);
            } catch (Throwable var3) {
            }
         }
      } catch (Throwable var4) {
      }
   }

   public boolean isMusicActive() {
      try {
         return (Boolean)this.entityData.get(DATA_MUSIC_ACTIVE);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public boolean isPhaseTwo() {
      try {
         return this.getHealth() <= this.getMaxHealth() * 0.5F;
      } catch (Throwable ignored) {
         return false;
      }
   }

   public boolean hasEnteredPhaseTwo() {
      return this.phaseTwoBurstTriggered || this.isPhaseTwo();
   }

   public void playPhaseTwoFinisherSound() {
      if (this.hasEnteredPhaseTwo()) {
         try {
            this.playSound(SoundRegistry.WARLORD_PHASE_TWO_ATTACK, 1.1F, 0.9F + this.getRandom().nextFloat() * 0.2F);
         } catch (Throwable var2) {
         }
      }
   }

   public int getMusicPhase() {
      if (!this.isMusicActive()) {
         return 0;
      } else {
         return this.isPhaseTwo() ? 2 : 1;
      }
   }

   public boolean isActive() {
      try {
         return this.level() != null && this.level().isClientSide() ? (Boolean)this.entityData.get(DATA_ACTIVE) : this.active;
      } catch (Throwable ignored) {
         return this.active;
      }
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return this.hasEnteredPhaseTwo() ? SoundRegistry.WARLORD_PHASE_TWO_HURT : super.getHurtSound(damageSource);
   }

   protected SoundEvent getDeathSound() {
      return this.hasEnteredPhaseTwo() ? SoundRegistry.WARLORD_PHASE_TWO_DEATH : super.getDeathSound();
   }

   public boolean fireImmune() {
      return true;
   }

   private class DormantGoal extends Goal {
      public DormantGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         return !WarlordEntity.this.active && WarlordEntity.this.isAlive();
      }

      public void start() {
         try {
            WarlordEntity.this.getNavigation().stop();
         } catch (Throwable var2) {
         }
      }

      public void tick() {
         try {
            WarlordEntity.this.getNavigation().stop();
            if (!WarlordEntity.this.level().isClientSide()) {
               Player p = WarlordEntity.this.level().getNearestPlayer(WarlordEntity.this, 3.5);
               if (p != null && p.isAlive() && !p.isCreative() && !p.isSpectator() && WarlordEntity.this.hasFullArmor(p)) {
                  WarlordEntity.this.setTarget(p);
                  WarlordEntity.this.setActive(true);
               }
            }
         } catch (Throwable var2) {
         }
      }
   }
}
