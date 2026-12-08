package com.shioh.sengoku.mixin;

import com.shioh.sengoku.registry.ModEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidWaveSpawnMixin {
   @Shadow
   private int groupsSpawned;
   @Shadow
   private boolean active;
   @Shadow
   private long ticksActive;
   @Shadow
   private BlockPos center;
   @Shadow
   private boolean started;
   private static final Set<String> spawnedWaves = new HashSet<>();
   private int lastGroupsSpawned = 0;

   @Inject(method = "tick", at = @At("TAIL"))
   private void spawnCustomRaiders(ServerLevel serverLevel, CallbackInfo ci) {
      Raid raid = (Raid)(Object)this;
      if (this.started && this.active && this.groupsSpawned > 0) {
         if (this.groupsSpawned != this.lastGroupsSpawned) {
            this.lastGroupsSpawned = this.groupsSpawned;
            String waveKey = System.identityHashCode(raid) + "_" + this.groupsSpawned;
            if (!spawnedWaves.contains(waveKey)) {
               spawnedWaves.add(waveKey);
               if (spawnedWaves.size() > 100) {
                  spawnedWaves.clear();
               }

               int wave = this.groupsSpawned;
               int[] banditCounts = new int[]{1, 1, 2, 1, 2, 2, 3, 3};
               int[] roninCounts = new int[]{1, 1, 1, 2, 2, 2, 3, 3};
               int waveIndex = wave - 1;
               if (waveIndex >= 0 && waveIndex < banditCounts.length) {
                  for (int i = 0; i < banditCounts[waveIndex]; i++) {
                     this.spawnCustomRaider(ModEntities.BANDIT, raid, serverLevel, this.center, wave);
                  }

                  for (int i = 0; i < roninCounts[waveIndex]; i++) {
                     this.spawnCustomRaider(ModEntities.RONIN, raid, serverLevel, this.center, wave);
                  }
               }
            }
         }
      }
   }

   private void spawnCustomRaider(EntityType<? extends Raider> entityType, Raid raid, ServerLevel level, BlockPos center, int wave) {
      Raider raider = (Raider)entityType.create(level, EntitySpawnReason.EVENT);
      if (raider != null) {
         int distance = 50 + level.random.nextInt(31);
         double angle = level.random.nextDouble() * Math.PI * 2.0;
         int offsetX = (int)(Math.cos(angle) * distance);
         int offsetZ = (int)(Math.sin(angle) * distance);
         BlockPos spawnPos = center.offset(offsetX, 0, offsetZ);
         BlockPos groundPos = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos);
         raider.snapTo(groundPos.getX() + 0.5, groundPos.getY(), groundPos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
         raider.finalizeSpawn(level, level.getCurrentDifficultyAt(groundPos), EntitySpawnReason.EVENT, null);
         level.addFreshEntityWithPassengers(raider);
         raid.joinRaid(level, wave, raider, groundPos, true);
      }
   }
}
