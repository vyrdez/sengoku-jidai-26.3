package com.shioh.sengoku.entity.ai;

import net.minecraft.world.entity.EntityTypes;


import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class NightZombiePatrolSpawner implements CustomSpawner {
   public static final NightZombiePatrolSpawner INSTANCE = new NightZombiePatrolSpawner();
   private int nextTick;
   private final List<NightZombiePatrolSpawner.SpawnRecord> recentSpawns = new ArrayList<>();
   private static final int MIN_SPAWN_DISTANCE = 150;
   private static final long SPAWN_RECORD_LIFETIME = 6000L;

   public void tick(ServerLevel level, boolean spawnHostiles) {
      this.tick(level, spawnHostiles, false);
   }

   public int tick(ServerLevel level, boolean spawnHostiles, boolean spawnPassives) {
      if (!spawnHostiles) {
         return 0;
      }

      if (!level.getGameRules().get(GameRules.SPAWN_PATROLS)) {
         return 0;
      }

      RandomSource random = level.random;
      this.nextTick--;
      if (this.nextTick > 0) {
         return 0;
      }

      SengokuConfig config = SengokuConfig.getInstance();
      this.nextTick = config.nightZombiePatrolCheckInterval + random.nextInt(Math.max(1, config.nightZombiePatrolCheckInterval));
      long currentTime = level.getGameTime();
      this.recentSpawns.removeIf(record -> currentTime - record.time > 6000L);
      long dayTime = level.getDefaultClockTime() % 24000L;
      if (dayTime >= 13000L && dayTime <= 23000L) {
         if (random.nextFloat() > config.nightZombiePatrolSpawnChance) {
            return 0;
         }

         int playerCount = level.players().size();
         if (playerCount < 1) {
            return 0;
         }

         ServerPlayer player = (ServerPlayer)level.players().get(random.nextInt(playerCount));
         if (player.isSpectator()) {
            return 0;
         }

         int spawnDistance = (20 + random.nextInt(29)) * (random.nextBoolean() ? -1 : 1);
         MutableBlockPos spawnPos = player.blockPosition().mutable().move(spawnDistance, 0, spawnDistance);
         spawnPos.setY(level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ()));
         if (!level.isLoaded(spawnPos)) {
            return 0;
         }

         BlockPos immutablePos = spawnPos.immutable();

         for (NightZombiePatrolSpawner.SpawnRecord record : this.recentSpawns) {
            if (record.pos.distSqr(immutablePos) < 22500.0) {
               return 0;
            }
         }

         BlockState spawnBlock = level.getBlockState(spawnPos);
         if (!spawnBlock.isAir() && !spawnBlock.canBeReplaced()) {
            return 0;
         }

         BlockState blockBelow = level.getBlockState(spawnPos.below());
         if (!this.isValidSpawnBlock(blockBelow)) {
            return 0;
         }

         int spawned = this.spawnPatrol(level, spawnPos, random, player);
         if (spawned > 0) {
            this.recentSpawns.add(new NightZombiePatrolSpawner.SpawnRecord(immutablePos, level.getGameTime()));
         }

         return spawned;
      } else {
         return 0;
      }
   }

   public int forceSpawnPatrol(ServerLevel level, BlockPos pos, RandomSource random) {
      return this.spawnPatrol(level, pos, random, null);
   }

   private int spawnPatrol(ServerLevel level, BlockPos pos, RandomSource random, Player nearPlayer) {
      int patrolSize = 2 + random.nextInt(4);
      int spawned = 0;
      boolean oniBruteUnlocked = this.hasObtainArmorUnlockNearby(level, pos, nearPlayer);

      for (int i = 0; i < patrolSize; i++) {
         BlockPos spawnPos = pos.offset(random.nextInt(4) - 2, 0, random.nextInt(4) - 2);
         int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ());
         spawnPos = new BlockPos(spawnPos.getX(), surfaceY, spawnPos.getZ());
         if (i == 0) {
            if (this.spawnPatrolLeader(level, spawnPos, random, oniBruteUnlocked)) {
               spawned++;
            }
         } else if (this.spawnPatrolMember(level, spawnPos, random)) {
            spawned++;
         }
      }

      return spawned;
   }

   private boolean spawnPatrolLeader(ServerLevel level, BlockPos pos, RandomSource random, boolean oniBruteUnlocked) {
      EntityType<?> entityType = oniBruteUnlocked ? ModEntities.ONI_BRUTE : EntityTypes.ZOMBIE;
      if (entityType.create(level, EntitySpawnReason.PATROL) instanceof Mob leader) {
         leader.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         leader.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         level.addFreshEntity(leader);
         leader.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
   }

   private boolean hasObtainArmorUnlockNearby(ServerLevel level, BlockPos spawnPos, Player nearPlayer) {
      try {
         if (nearPlayer != null && this.playerHasObtainArmorAdvancement(nearPlayer)) {
            return true;
         }

         for (ServerPlayer p : level.players()) {
            try {
               if (p.distanceToSqr(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5) <= 4096.0 && this.playerHasObtainArmorAdvancement(p)) {
                  return true;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private boolean playerHasObtainArmorAdvancement(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            Identifier advancementId = Identifier.fromNamespaceAndPath("minecraft", "story/obtain_armor");
            PlayerAdvancements advancements = serverPlayer.getAdvancements();
            AdvancementProgress progress = advancements.getOrStartProgress(serverPlayer.level().getServer().getAdvancements().get(advancementId));
            return progress != null && progress.isDone();
         } catch (Throwable ignored) {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean spawnPatrolMember(ServerLevel level, BlockPos pos, RandomSource random) {
      EntityType<?> entityType = EntityTypes.ZOMBIE;
      if (entityType.create(level, EntitySpawnReason.PATROL) instanceof Mob member) {
         member.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         member.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         level.addFreshEntity(member);
         member.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
   }

   private boolean isValidSpawnBlock(BlockState state) {
      return state.is(Blocks.DIRT)
         || state.is(Blocks.GRASS_BLOCK)
         || state.is(Blocks.COARSE_DIRT)
         || state.is(Blocks.SAND)
         || state.is(Blocks.GRAVEL)
         || state.is(Blocks.ROOTED_DIRT)
         || state.is(Blocks.PODZOL)
         || state.is(Blocks.SNOW)
         || state.is(Blocks.SNOW_BLOCK);
   }

   private static class SpawnRecord {
      final BlockPos pos;
      final long time;

      SpawnRecord(BlockPos pos, long time) {
         this.pos = pos;
         this.time = time;
      }
   }
}
