package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class SpawnOnTagMixin {
   @Inject(method = "checkMobSpawnRules", at = @At("HEAD"), cancellable = true)
   private static void sengoku$restrictYokaiSpawns(
      EntityType<?> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
   ) {
      if (spawnType == EntitySpawnReason.NATURAL || spawnType == EntitySpawnReason.CHUNK_GENERATION || spawnType == EntitySpawnReason.STRUCTURE) {
         Identifier eid = BuiltInRegistries.ENTITY_TYPE.getKey(type);
         if (eid != null) {
            String p = eid.getPath();
            if ("onikuma".equals(p) || "hitotsume_nyudo".equals(p) || "sarugami".equals(p) || "crow".equals(p) || "macaque".equals(p)) {
               BlockPos groundPos = pos.below();
               BlockState spaceState = level.getBlockState(pos);
               BlockState groundState = level.getBlockState(groundPos);
               sengokuFabric.LOGGER.info("[sengoku] SpawnOnTagMixin check for {} at {} spawnType={}", new Object[]{type, pos, spawnType});
               if (!spaceState.isAir()) {
                  cir.setReturnValue(false);
               } else if (groundState.isAir()) {
                  cir.setReturnValue(false);
               } else if (!groundState.getFluidState().isEmpty()) {
                  sengokuFabric.LOGGER.debug("[sengoku] Blocked {} spawn: ground fluid present at {}", type, groundPos);
                  cir.setReturnValue(false);
               } else if (!spaceState.getFluidState().isEmpty()) {
                  sengokuFabric.LOGGER.debug("[sengoku] Blocked {} spawn: space fluid present at {}", type, pos);
                  cir.setReturnValue(false);
               } else if (groundState.getCollisionShape(level, groundPos).isEmpty()) {
                  sengokuFabric.LOGGER.debug("[sengoku] Blocked {} spawn: ground collision empty at {}", type, groundPos);
                  cir.setReturnValue(false);
               }
            }
         }
      }
   }
}
