package com.shioh.sengoku.entity;

import net.minecraft.server.level.ServerLevel;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

public class OniBruteEntity extends Zombie {
   private int stepHeightApplyTimer = 0;

   public OniBruteEntity(EntityType<? extends OniBruteEntity> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 40.0)
         .add(Attributes.ATTACK_DAMAGE, 10.0)
         .add(Attributes.ARMOR, 6.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.5)
         .add(Attributes.STEP_HEIGHT, 3.0);
   }

   public static boolean checkOniBruteSpawnRules(
      EntityType<OniBruteEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      try {
         int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
         if (blockLight > 7) {
            return false;
         }
      } catch (Throwable var6) {
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getDeathSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return null;
   }

   public void aiStep() {
      super.aiStep();

      try {
         if (!this.level().isClientSide() && this.random.nextInt(200) == 0) {
            SoundEvent ambient = !this.isAggressive() && this.getTarget() == null ? SoundRegistry.ONI_BRUTE_AMBIENT : SoundRegistry.ONI_BRUTE_AMBIENT_AGGRO;
            if (ambient != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ambient, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
         }
      } catch (Throwable var3) {
      }
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      boolean res = super.hurtServer(serverLevel, source, amount);

      try {
         if (res && !this.level().isClientSide()) {
            SoundEvent hurt = SoundRegistry.ONI_BRUTE_HURT;
            if (hurt != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), hurt, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
         }
      } catch (Throwable var5) {
      }

      return res;
   }

   public void die(DamageSource source) {
      try {
         if (!this.level().isClientSide()) {
            SoundEvent death = SoundRegistry.ONI_BRUTE_DEATH;
            if (death != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), death, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
         }
      } catch (Throwable var3) {
      }

      super.die(source);
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      try {
         this.playSound(SoundEvents.ZOMBIE_STEP, 0.8F, 0.8F);
      } catch (Throwable var4) {
      }
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      boolean result = super.doHurtTarget(serverLevel, target);

      try {
         if (result && target instanceof LivingEntity living) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double mag = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
            living.knockback(1.5, dx / mag, dz / mag, this.damageSources().mobAttack(this), 0.0F);
         }
      } catch (Throwable var10) {
      }

      return result;
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      super.populateDefaultEquipmentSlots(random, difficulty);

      try {
         if (random.nextDouble() < 0.25) {
            Item item = (Item)BuiltInRegistries.ITEM.getValue(sengokuFabric.asId("stone_kanabo"));
            if (item != null) {
               this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
               this.setDropChance(EquipmentSlot.MAINHAND, 0.5F);
            }
         }
      } catch (Throwable var4) {
      }
   }

   public void setBaby(boolean baby) {
   }

   private void maintainStepHeight() {
      if (this.stepHeightApplyTimer <= 0) {
         try {
            Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
            stepHeightField.setAccessible(true);
            float current = stepHeightField.getFloat(this);
            if (Float.compare(current, 3.0F) != 0) {
               stepHeightField.setFloat(this, 3.0F);
            }
         } catch (Exception var3) {
         }

         this.stepHeightApplyTimer = 40;
      } else {
         this.stepHeightApplyTimer--;
      }
   }
}
