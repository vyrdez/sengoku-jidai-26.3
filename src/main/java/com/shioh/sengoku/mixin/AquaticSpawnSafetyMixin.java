package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnPlacements.class)
public class AquaticSpawnSafetyMixin {
   @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
   private static <T extends Entity> void sengoku$blockNonWaterOnAquaticSpawns(
      EntityType<T> entityType, ServerLevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
   ) {
      try {
         if (entityType != ModEntities.KOJIN && entityType != ModEntities.NINGYO && entityType != ModEntities.KAMIIKE_HIME && entityType != ModEntities.AKUGYO) {
            return;
         }

         BlockState spaceState = level.getBlockState(pos);
         BlockState groundState = level.getBlockState(pos.below());
         if (!spaceState.getFluidState().is(FluidTags.WATER) || !groundState.getFluidState().is(FluidTags.WATER)) {
            sengokuFabric.LOGGER
               .debug(
                  "[sengoku] Blocking aquatic spawn {} at {} because spaceWater={} groundWater={}",
                  new Object[]{entityType, pos, spaceState.getFluidState().is(FluidTags.WATER), groundState.getFluidState().is(FluidTags.WATER)}
               );
            cir.setReturnValue(false);
            return;
         }
      } catch (Throwable var8) {
      }
   }

   @Inject(method = "isSpawnPositionOk", at = @At("HEAD"), cancellable = true)
   private static void sengoku$isSpawnPositionOkAquatic(EntityType<?> entityType, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (entityType != ModEntities.KOJIN && entityType != ModEntities.NINGYO && entityType != ModEntities.KAMIIKE_HIME && entityType != ModEntities.AKUGYO) {
            return;
         }

         BlockState below = level.getBlockState(pos.below());
         if (!below.getFluidState().is(FluidTags.WATER)) {
            sengokuFabric.LOGGER.debug("[sengoku] isSpawnPositionOk blocking aquatic mod entity {} at {} because below not water", entityType, pos);
            cir.setReturnValue(false);
         }
      } catch (Throwable var5) {
      }
   }
}
