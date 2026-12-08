package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class BanditPatrolSpawner implements CustomSpawner {
   public static final BanditPatrolSpawner INSTANCE = new BanditPatrolSpawner();
   private int nextTick;
   private final List<BanditPatrolSpawner.SpawnRecord> recentSpawns = new ArrayList<>();
   private static final int MIN_SPAWN_DISTANCE = 200;
   private static final long SPAWN_RECORD_LIFETIME = 6000L;
   private static final int RESPAWN_PROXIMITY_CHUNK_MARGIN = 5;
   private static final float RESPAWN_PROXIMITY_SPAWN_MULTIPLIER = 0.4F;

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
      this.nextTick = config.banditPatrolCheckInterval + random.nextInt(Math.max(1, config.banditPatrolCheckInterval));
      long currentTime = level.getGameTime();
      this.recentSpawns.removeIf(record -> currentTime - record.time > 6000L);
      long dayTime = level.getDefaultClockTime() % 24000L;
      if (dayTime < 13000L && dayTime >= 0L) {
         if (!config.banditPatrolsEnabled) {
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

         int spawnDistance = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
         MutableBlockPos spawnPos = player.blockPosition().mutable().move(spawnDistance, 0, spawnDistance);
         spawnPos.setY(level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ()));
         if (this.isNearAnyPlayerRespawn(level, spawnPos) && random.nextFloat() > 0.4F) {
            return 0;
         }

         if (!level.isLoaded(spawnPos)) {
            return 0;
         }

         BlockPos immutablePos = spawnPos.immutable();

         for (BanditPatrolSpawner.SpawnRecord record : this.recentSpawns) {
            if (record.pos.distSqr(immutablePos) < 40000.0) {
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

         if (level.getBrightness(LightLayer.BLOCK, spawnPos) > 0) {
            return 0;
         }

         int spawned = this.spawnPatrol(level, spawnPos, random, player);
         if (spawned > 0) {
            this.recentSpawns.add(new BanditPatrolSpawner.SpawnRecord(immutablePos, level.getGameTime()));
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
      if (this.hasCoverMeUnlockNearby(level, pos, nearPlayer) && random.nextFloat() < 0.25F) {
         return this.spawnEliteRoninPatrol(level, pos, random);
      }

      int patrolSize = 1 + random.nextInt(3);
      boolean roninUnlocked = this.hasSmeltIronUnlockNearby(level, pos, nearPlayer);
      boolean roninUseIronWeapons = this.hasMineDiamondUnlockNearby(level, pos, nearPlayer);

      try {
         boolean nearbyHasAdv = false;
         if (nearPlayer != null && this.playerHasCoverMeAdvancement(nearPlayer)) {
            nearbyHasAdv = true;
         }

         if (!nearbyHasAdv) {
            for (ServerPlayer p : level.players()) {
               try {
                  if (p.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) <= 4096.0 && this.playerHasCoverMeAdvancement(p)) {
                     nearbyHasAdv = true;
                     break;
                  }
               } catch (Throwable var14) {
               }
            }
         }

         if (nearbyHasAdv) {
            patrolSize += 2;
         }
      } catch (Throwable var15) {
      }

      int spawned = 0;
      boolean leaderIsRonin = roninUnlocked && random.nextFloat() < 0.7F;

      for (int i = 0; i < patrolSize; i++) {
         BlockPos spawnPos = pos.offset(random.nextInt(4) - 2, 0, random.nextInt(4) - 2);
         int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ());
         spawnPos = new BlockPos(spawnPos.getX(), surfaceY, spawnPos.getZ());
         if (level.getBrightness(LightLayer.BLOCK, spawnPos) <= 0) {
            if (i == 0) {
               if (this.spawnPatrolLeader(level, spawnPos, random, leaderIsRonin, roninUseIronWeapons)) {
                  spawned++;
               }
            } else {
               boolean spawnBandit = !roninUnlocked || random.nextFloat() < 0.6F;
               if (this.spawnPatrolMember(level, spawnPos, random, spawnBandit, roninUseIronWeapons)) {
                  spawned++;
               }
            }
         }
      }

      return spawned;
   }

   private int spawnEliteRoninPatrol(ServerLevel level, BlockPos pos, RandomSource random) {
      RoninEntity ronin = (RoninEntity)ModEntities.RONIN.create(level, EntitySpawnReason.PATROL);
      if (ronin != null) {
         ronin.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         ronin.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         ronin.sengoku$setElite(true);
         level.addFreshEntity(ronin);
         ronin.addTag("sengoku_patrol");
         return 1;
      } else {
         return 0;
      }
   }

   private boolean hasCoverMeUnlockNearby(ServerLevel level, BlockPos spawnPos, Player nearPlayer) {
      try {
         if (nearPlayer != null && this.playerHasCoverMeAdvancement(nearPlayer)) {
            return true;
         }

         for (ServerPlayer p : level.players()) {
            try {
               if (p.distanceToSqr(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5) <= 4096.0 && this.playerHasCoverMeAdvancement(p)) {
                  return true;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private boolean isNearAnyPlayerRespawn(ServerLevel level, BlockPos spawnPos) {
      try {
         int spawnChunkX = spawnPos.getX() >> 4;
         int spawnChunkZ = spawnPos.getZ() >> 4;

         for (ServerPlayer sp : level.players()) {
            try {
               BlockPos bedPos = (sp.getRespawnConfig() != null && sp.getRespawnConfig().respawnData() != null)
                  ? sp.getRespawnConfig().respawnData().pos()
                  : null;
               if (bedPos != null) {
                  int bedChunkX = bedPos.getX() >> 4;
                  int bedChunkZ = bedPos.getZ() >> 4;
                  int dx = Math.abs(spawnChunkX - bedChunkX);
                  int dz = Math.abs(spawnChunkZ - bedChunkZ);
                  if (Math.max(dx, dz) <= 5) {
                     return true;
                  }
               }
            } catch (Throwable var15) {
            }
         }
      } catch (Throwable var16) {
      }

      return false;
   }

   private boolean playerHasCoverMeAdvancement(Player player) {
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

   private boolean hasSmeltIronUnlockNearby(ServerLevel level, BlockPos spawnPos, Player nearPlayer) {
      try {
         if (nearPlayer != null && this.playerHasSmeltIronAdvancement(nearPlayer)) {
            return true;
         }

         for (ServerPlayer p : level.players()) {
            try {
               if (p.distanceToSqr(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5) <= 4096.0 && this.playerHasSmeltIronAdvancement(p)) {
                  return true;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private boolean playerHasSmeltIronAdvancement(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            Identifier advancementId = Identifier.fromNamespaceAndPath("minecraft", "story/smelt_iron");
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

   private boolean hasMineDiamondUnlockNearby(ServerLevel level, BlockPos spawnPos, Player nearPlayer) {
      try {
         if (nearPlayer != null && this.playerHasMineDiamondAdvancement(nearPlayer)) {
            return true;
         }

         for (ServerPlayer p : level.players()) {
            try {
               if (p.distanceToSqr(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5) <= 4096.0 && this.playerHasMineDiamondAdvancement(p)) {
                  return true;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private boolean playerHasMineDiamondAdvancement(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            Identifier advancementId = Identifier.fromNamespaceAndPath("minecraft", "story/mine_diamond");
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

   private boolean spawnPatrolLeader(ServerLevel level, BlockPos pos, RandomSource random, boolean isRonin, boolean roninUseIronWeapons) {
      EntityType<?> entityType = isRonin ? ModEntities.RONIN : ModEntities.BANDIT;
      if (entityType.create(level, EntitySpawnReason.PATROL) instanceof Mob leader) {
         leader.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         leader.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         if (isRonin && roninUseIronWeapons) {
            leader.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
         }

         level.addFreshEntity(leader);
         leader.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
   }

   private boolean spawnPatrolMember(ServerLevel level, BlockPos pos, RandomSource random, boolean isBandit, boolean roninUseIronWeapons) {
      EntityType<?> entityType = isBandit ? ModEntities.BANDIT : ModEntities.RONIN;
      if (entityType.create(level, EntitySpawnReason.PATROL) instanceof Mob member) {
         member.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         member.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         if (!isBandit && roninUseIronWeapons) {
            member.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
         }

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
         || state.is(Blocks.FARMLAND)
         || state.is(Blocks.MYCELIUM)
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
