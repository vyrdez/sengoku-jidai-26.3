package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.util.RaidSpawnSuppressionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnPlacements.class)
public class SpawnPlacementsMixin {
   @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
   private static <T extends Entity> void sengoku$blockFluidOnGroundSpawns(
      EntityType<T> entityType, ServerLevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
   ) {
      try {
         Identifier eid = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
         if (eid == null) {
            return;
         }

         String p = eid.getPath();
         if (!"onikuma".equals(p) && !"hitotsume_nyudo".equals(p) && !"sarugami".equals(p) && !"crow".equals(p) && !"macaque".equals(p) && !"omukade".equals(p)
            )
          {
            return;
         }

         BlockPos groundPos = pos.below();
         BlockState spaceState = level.getBlockState(pos);
         BlockState groundState = level.getBlockState(groundPos);
         if (!spaceState.getFluidState().isEmpty() || !groundState.getFluidState().isEmpty()) {
            sengokuFabric.LOGGER
               .debug(
                  "[sengoku] Blocking spawn {} at {} because spaceFluid={} groundFluid={}",
                  new Object[]{entityType, pos, !spaceState.getFluidState().isEmpty(), !groundState.getFluidState().isEmpty()}
               );
            cir.setReturnValue(false);
            return;
         }

         if (groundState.isAir() || groundState.getCollisionShape(level, groundPos).isEmpty()) {
            sengokuFabric.LOGGER
               .debug(
                  "[sengoku] Blocking spawn {} at {} because groundAir={} collisionEmpty={}",
                  new Object[]{entityType, pos, groundState.isAir(), groundState.getCollisionShape(level, groundPos).isEmpty()}
               );
            cir.setReturnValue(false);
         }
      } catch (Throwable var11) {
      }
   }

   @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
   private static <T extends Entity> void sengoku$moonPhaseCheck(
      EntityType<T> entityType, ServerLevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
   ) {
      if (spawnType == EntitySpawnReason.NATURAL) {
         if (level.getLevel().dimension() == Level.OVERWORLD) {
            if (pos.getY() > 62) {
               if (entityType.getCategory() == MobCategory.MONSTER) {
                  int moonPhase = level.getLevel().environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, pos).index();

                  float cancelChance = switch (moonPhase) {
                     case 0 -> 1.0F;
                     case 1 -> 0.7F;
                     case 2 -> 0.5F;
                     case 3 -> 0.3F;
                     case 4 -> 0.0F;
                     case 5 -> 0.3F;
                     case 6 -> 0.5F;
                     case 7 -> 0.7F;
                     default -> 0.0F;
                  };
                  if (cancelChance > 0.0F && random.nextFloat() < cancelChance) {
                     cir.setReturnValue(false);
                  }
               }
            }
         }
      }
   }

   @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
   private static <T extends Entity> void sengoku$raidSuppressionCheck(
      EntityType<T> entityType, ServerLevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
   ) {
      try {
         if (spawnType != EntitySpawnReason.NATURAL) {
            return;
         }

         if (level.getLevel().dimension() != Level.OVERWORLD) {
            return;
         }

         if (entityType.getCategory() != MobCategory.MONSTER) {
            return;
         }

         if (!RaidSpawnSuppressionUtil.allowedDuringRaid(level, pos, entityType)) {
            sengokuFabric.LOGGER.debug("[sengoku] Blocking natural spawn of {} at {} due to active raid nearby", entityType, pos);
            cir.setReturnValue(false);
         }
      } catch (Throwable t) {
         sengokuFabric.LOGGER.debug("[sengoku] raidSuppressionCheck error for {} at {}: {}", new Object[]{entityType, pos, t.toString()});
      }
   }

   @Inject(method = "isSpawnPositionOk", at = @At("HEAD"), cancellable = true)
   private static void sengoku$isSpawnPositionOk(EntityType<?> entityType, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (entityType != ModEntities.ONIKUMA
            && entityType != ModEntities.HITOTSUME_NYUDO
            && entityType != ModEntities.SARUGAMI
            && entityType != ModEntities.CROW
            && entityType != ModEntities.MACAQUE
            && entityType != ModEntities.OMUKADE) {
            return;
         }

         if (SpawnPlacements.getPlacementType(entityType) != SpawnPlacementTypes.ON_GROUND) {
            return;
         }

         BlockState ground = level.getBlockState(pos.below());
         if (!ground.getFluidState().isEmpty()) {
            sengokuFabric.LOGGER.debug("[sengoku] isSpawnPositionOk blocking mod entity {} at {} because ground fluid present", entityType, pos);
            cir.setReturnValue(false);
         }
      } catch (Throwable var5) {
      }
   }
}
