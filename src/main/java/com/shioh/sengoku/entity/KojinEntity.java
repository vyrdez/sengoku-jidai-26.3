package com.shioh.sengoku.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;

public class KojinEntity extends Drowned {
   private static final double WATER_SPEED = 0.5;
   private static final double LAND_SPEED = 0.15;

   public KojinEntity(EntityType<? extends KojinEntity> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Drowned.createAttributes().add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.6).add(Attributes.MOVEMENT_SPEED, 0.5);
   }

   public static boolean checkKojinSpawnRules(EntityType<KojinEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      try {
         if (!level.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
         }

         if (!level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return false;
         }

         int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
         if (blockLight > 7) {
            return false;
         }
      } catch (Throwable var6) {
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   protected void registerGoals() {
      super.registerGoals();
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide()) {
         AttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speedAttr != null) {
            double target = this.isInWater() ? 0.5 : 0.15;
            if (speedAttr.getBaseValue() != target) {
               speedAttr.setBaseValue(target);
            }
         }
      }
   }
}
