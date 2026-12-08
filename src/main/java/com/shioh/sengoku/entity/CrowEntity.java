package com.shioh.sengoku.entity;

import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class CrowEntity extends Parrot {
   public CrowEntity(EntityType<? extends Parrot> type, Level level) {
      super(type, level);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.FLYING_SPEED, 0.4).add(Attributes.MOVEMENT_SPEED, 0.2);
   }

   @Nullable
   public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      return null;
   }

   public SoundEvent getAmbientSound() {
      return SoundRegistry.CROW_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.CROW_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.CROW_DEATH;
   }

   public static boolean checkCrowSpawnRules(EntityType<Parrot> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
      try {
         if (level instanceof Level lvl) {
            int nearby = lvl.getEntitiesOfClass(CrowEntity.class, new AABB(pos).inflate(22.0), e -> true).size();
            if (nearby >= 14) {
               return false;
            }
         }
      } catch (Throwable var7) {
      }

      return Parrot.checkParrotSpawnRules(type, level, spawnType, pos, random);
   }
}
