package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.init.ThrowableArrowReg;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.system.StealthCritCooldownManager;
import com.shioh.sengoku.util.PlayerNoiseTracker;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class KunaiEntity extends AbstractArrow {
   private ItemStack kunaiItem;
   private double baseDamage = 3.0;
   private int knockback = 0;

   public KunaiEntity(EntityType<? extends KunaiEntity> entityType, Level level) {
      super(entityType, level);
      this.kunaiItem = new ItemStack(ThrowableArrowReg.POISON_KUNAI);
   }

   public KunaiEntity(Level level, LivingEntity shooter, ItemStack stack) {
      super(ModEntities.KUNAI, shooter, level, stack, null);
      this.kunaiItem = stack.copy();
      this.baseDamage = 3.0;
   }

   public KunaiEntity(Level level, double x, double y, double z, ItemStack stack) {
      super(ModEntities.KUNAI, x, y, z, level, stack, null);
      this.kunaiItem = stack.copy();
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
   }

   public void tick() {
      super.tick();
      if (!this.isInGround()) {
         Vec3 motion = this.getDeltaMovement();
         if (motion.lengthSqr() > 1.0E-4) {
            double horizontalDistance = motion.horizontalDistance();
            this.setYRot((float)(Math.atan2(motion.x, motion.z) * (180.0 / Math.PI)));
            this.setXRot((float)(Math.atan2(motion.y, horizontalDistance) * (180.0 / Math.PI)));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
         }
      }

      if (this.isInGround() && this.tickCount > 1200) {
         this.discard();
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      float velocity = (float)this.getDeltaMovement().length();
      float damage = Math.max(1.0F, (float)Math.ceil(velocity * this.baseDamage));
      if (owner instanceof Player player && entity instanceof Mob mob) {
         boolean noisy = false;

         try {
            noisy = PlayerNoiseTracker.getInstance().isNoisy(player);
         } catch (Throwable var13) {
         }

         boolean hasDetected = mob.getTarget() == player || mob.getLastHurtByMob() == player;
         if (!noisy && !hasDetected) {
            boolean allowed = true;

            try {
               allowed = StealthCritCooldownManager.getInstance().tryConsume(player, (LivingEntity)entity, 200L);
            } catch (Throwable var12) {
            }

            if (allowed) {
               damage *= 2.0F;
            }
         }
      }

      DamageSource damageSource = this.damageSources().arrow(this, (Entity)(owner != null ? owner : this));
      if (entity.hurtOrSimulate(damageSource, damage)) {
         if (entity.getType() == EntityTypes.ENDERMAN) {
            return;
         }

         if (entity instanceof LivingEntity livingEntity) {
            if (this.knockback > 0) {
               Vec3 kb = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(this.knockback * 0.6);
               if (kb.lengthSqr() > 0.0) {
                  livingEntity.push(kb.x, 0.1, kb.z);
               }
            }

            if (this.kunaiItem != null && !this.kunaiItem.isEmpty() && this.kunaiItem.has(DataComponents.POTION_CONTENTS)) {
               PotionContents contents = (PotionContents)this.kunaiItem.get(DataComponents.POTION_CONTENTS);
               if (contents != null && !contents.equals(PotionContents.EMPTY)) {
                  for (MobEffectInstance effect : contents.getAllEffects()) {
                     livingEntity.addEffect(
                        new MobEffectInstance(effect.getEffect(), effect.getDuration(), effect.getAmplifier(), effect.isAmbient(), effect.isVisible()), owner
                     );
                  }
               }
            }

            if (!this.level().isClientSide() && owner instanceof LivingEntity) {
               EnchantmentHelper.doPostAttackEffects((ServerLevel)this.level(), livingEntity, damageSource);
            }

            this.doPostHurtEffects(livingEntity);
         }

         if (!this.level().isClientSide()) {
            this.pickup = owner instanceof Player ? Pickup.ALLOWED : Pickup.DISALLOWED;
            this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.2F);
         }
      }
   }

   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      if (!this.level().isClientSide()) {
         Entity owner = this.getOwner();
         this.pickup = owner instanceof Player ? Pickup.ALLOWED : Pickup.DISALLOWED;
      }

      this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.0F);
   }

   private ItemStack safeKunaiItem() {
      return this.kunaiItem != null && !this.kunaiItem.isEmpty() ? this.kunaiItem : new ItemStack(ThrowableArrowReg.POISON_KUNAI);
   }

   protected ItemStack getDefaultPickupItem() {
      return this.safeKunaiItem().copy();
   }

   public ItemStack getWeaponItem() {
      return this.safeKunaiItem().copy();
   }

   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return SoundEvents.ARROW_HIT;
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      tag.read("KunaiItem", ItemStack.CODEC).ifPresent(item -> this.kunaiItem = item);
      this.baseDamage = tag.getDoubleOr("kunai_damage", this.baseDamage);
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.store("KunaiItem", ItemStack.CODEC, this.safeKunaiItem());
      tag.putDouble("kunai_damage", this.baseDamage);
   }

   public void setBaseDamage(double damage) {
      this.baseDamage = damage;
   }

   public double getBaseDamage() {
      return this.baseDamage;
   }

   public void setKnockback(int knockback) {
      this.knockback = knockback;
   }
}
