package com.shioh.sengoku.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;

public class GakiEntity extends Husk {
   public GakiEntity(EntityType<? extends GakiEntity> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Husk.createAttributes();
   }

   public static boolean checkGakiSpawnRules(EntityType<GakiEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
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

   protected void registerGoals() {
      super.registerGoals();

      try {
         this.goalSelector.addGoal(1, new AvoidEntityGoal(this, ZombifiedPiglin.class, 8.0F, 1.0, 1.2));
      } catch (Throwable var2) {
      }
   }
}
