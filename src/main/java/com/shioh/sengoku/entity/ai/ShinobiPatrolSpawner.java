package com.shioh.sengoku.entity.ai;

import net.minecraft.world.entity.EntityTypes;


import com.shioh.sengoku.config.SengokuConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class ShinobiPatrolSpawner implements CustomSpawner {
   public static final ShinobiPatrolSpawner INSTANCE = new ShinobiPatrolSpawner();
   private static final TagKey<Block> ALLOWED_GROUND = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "shinobi_spawnable_on"));
   private static final int MIN_SPAWN_DISTANCE = 150;
   private static final long SPAWN_RECORD_LIFETIME = 6000L;
   private int nextTick;
   private final List<ShinobiPatrolSpawner.SpawnRecord> recentSpawns = new ArrayList<>();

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
      if (!config.shinobiPatrolsEnabled) {
         return 0;
      }

      this.nextTick = config.shinobiPatrolCheckInterval + random.nextInt(Math.max(1, config.shinobiPatrolCheckInterval));
      long currentTime = level.getGameTime();
      this.recentSpawns.removeIf(record -> currentTime - record.time > 6000L);
      long dayTime = level.getDefaultClockTime() % 24000L;
      if (dayTime >= 13000L && dayTime <= 23000L) {
         if (random.nextDouble() > config.shinobiPatrolSpawnChance) {
            return 0;
         }

         List<ServerPlayer> validPlayers = level.players().stream().filter(p -> !p.isSpectator()).toList();
         if (validPlayers.isEmpty()) {
            return 0;
         }

         ServerPlayer player = validPlayers.get(random.nextInt(validPlayers.size()));
         int spawnDistance = (20 + random.nextInt(29)) * (random.nextBoolean() ? -1 : 1);
         MutableBlockPos spawnPos = player.blockPosition().mutable().move(spawnDistance, 0, spawnDistance);
         spawnPos.setY(level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ()));
         if (!level.isLoaded(spawnPos)) {
            return 0;
         }

         if (!level.canSeeSky(spawnPos)) {
            return 0;
         }

         BlockPos immutablePos = spawnPos.immutable();

         for (ShinobiPatrolSpawner.SpawnRecord record : this.recentSpawns) {
            if (record.pos.distSqr(immutablePos) < 22500.0) {
               return 0;
            }
         }

         BlockState spawnBlock = level.getBlockState(spawnPos);
         if (!spawnBlock.isAir() && !spawnBlock.canBeReplaced()) {
            return 0;
         }

         BlockState blockBelow = level.getBlockState(spawnPos.below());
         if (!blockBelow.is(ALLOWED_GROUND)) {
            return 0;
         }

         int spawned = this.spawnPatrol(level, spawnPos, random, player);
         if (spawned > 0) {
            this.recentSpawns.add(new ShinobiPatrolSpawner.SpawnRecord(immutablePos, level.getGameTime()));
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
      int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
      BlockPos spawnPos = new BlockPos(pos.getX(), surfaceY, pos.getZ());
      int patrolSize = 1;

      try {
         boolean nearbyHasSmelt = false;
         boolean nearbyHasDiamond = false;
         boolean nearbyHasShiny = false;
         if (nearPlayer != null) {
            if (this.playerHasSmeltIronAdvancement(nearPlayer)) {
               nearbyHasSmelt = true;
            }

            if (this.playerHasMineDiamondAdvancement(nearPlayer)) {
               nearbyHasDiamond = true;
            }

            if (this.playerHasShinyGearAdvancement(nearPlayer)) {
               nearbyHasShiny = true;
            }
         }

         if (!nearbyHasSmelt || !nearbyHasDiamond || !nearbyHasShiny) {
            for (ServerPlayer p : level.players()) {
               try {
                  if (p.distanceToSqr(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5) <= 4096.0) {
                     if (!nearbyHasSmelt && this.playerHasSmeltIronAdvancement(p)) {
                        nearbyHasSmelt = true;
                     }

                     if (!nearbyHasDiamond && this.playerHasMineDiamondAdvancement(p)) {
                        nearbyHasDiamond = true;
                     }

                     if (!nearbyHasShiny && this.playerHasShinyGearAdvancement(p)) {
                        nearbyHasShiny = true;
                     }
                  }
               } catch (Throwable var14) {
               }
            }
         }

         if (nearbyHasSmelt) {
            patrolSize++;
         }

         if (nearbyHasDiamond) {
            patrolSize++;
         }

         if (nearbyHasShiny) {
            patrolSize += 2;
         }
      } catch (Throwable var15) {
      }

      patrolSize = Math.min(6, Math.max(1, patrolSize));
      int spawned = 0;

      for (int i = 0; i < patrolSize; i++) {
         BlockPos s = spawnPos.offset(random.nextInt(4) - 2, 0, random.nextInt(4) - 2);
         int surface = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
         BlockPos finalPos = new BlockPos(s.getX(), surface, s.getZ());
         if (level.isLoaded(finalPos)
            && (level.getBlockState(finalPos).isAir() || level.getBlockState(finalPos).canBeReplaced())
            && this.spawnLeader(level, finalPos, random)) {
            spawned++;
         }
      }

      return spawned;
   }

   private boolean spawnLeader(ServerLevel level, BlockPos pos, RandomSource random) {
      Illusioner entity = (Illusioner)EntityTypes.ILLUSIONER.create(level, EntitySpawnReason.PATROL);
      if (entity instanceof Mob mob) {
         mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         level.addFreshEntity(mob);
         mob.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
   }

   private boolean playerHasSmeltIronAdvancement(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            Identifier advancementId = Identifier.fromNamespaceAndPath("shioh", "main/hunting_rats");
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

   private boolean playerHasMineDiamondAdvancement(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            Identifier advancementId = Identifier.fromNamespaceAndPath("shioh", "main/man_without_honor");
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

   private boolean playerHasShinyGearAdvancement(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            Identifier advancementId = Identifier.fromNamespaceAndPath("minecraft", "story/shiny_gear");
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

   private static class SpawnRecord {
      final BlockPos pos;
      final long time;

      SpawnRecord(BlockPos pos, long time) {
         this.pos = pos;
         this.time = time;
      }
   }
}
