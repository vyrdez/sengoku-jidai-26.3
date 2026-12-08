package com.shioh.sengoku.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;

public class KamiikeHimeEntity extends Guardian {
   public KamiikeHimeEntity(EntityType<? extends KamiikeHimeEntity> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Guardian.createAttributes();
   }

   public static boolean checkKamiikeHimeSpawnRules(
      EntityType<KamiikeHimeEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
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
}
