package com.shioh.sengoku.spawn;

import com.shioh.sengoku.entity.OmukadeEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public final class OmukadePatrolSpawner {
   private static final TagKey<Biome> OMUKADE_NOT_SPAWNABLE = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "omukade_not_spawnable")
   );
   private static final int INTERVAL_TICKS = 1800;
   private static final int MIN_SPAWNS_PER_INTERVAL = 0;
   private static final int MAX_SPAWNS_PER_INTERVAL = 1;
   private static final double SURFACE_PATROL_CHANCE = 0.18;
   private static final int MIN_RADIUS = 28;
   private static final int MAX_RADIUS = 72;
   private static final int MAX_NEARBY_OMUKADE = 1;
   private static final int SINGLE_INSTANCE_CHECK_RADIUS = 160;

   private OmukadePatrolSpawner() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         try {
            if (level.dimension() != Level.OVERWORLD) {
               return;
            }

            ServerLevel slevel = level;
            long time = slevel.getGameTime();
            if (time % 1800L != 0L) {
               return;
            }

            trySpawnPatrol(slevel);
         } catch (Throwable var4) {
         }
      }));
   }

   private static void trySpawnPatrol(ServerLevel slevel) {
      if (slevel.getGameRules().get(GameRules.SPAWN_MOBS)) {
         List<ServerPlayer> players = slevel.getPlayers(playerx -> !playerx.isSpectator());
         if (!players.isEmpty()) {
            RandomSource rand = slevel.getRandom();
            ServerPlayer player = players.get(rand.nextInt(players.size()));
            if (!hasActiveOmukadeNearAnyPlayer(slevel, players)) {
               if (hasObtainArmorUnlockNearby(slevel, player.blockPosition(), player)) {
                  int attempts = 0 + rand.nextInt(2);

                  for (int attempt = 0; attempt < attempts; attempt++) {
                     boolean surfacePatrol = rand.nextDouble() < 0.18;
                     BlockPos spawnPos = surfacePatrol ? findSurfaceSpawn(slevel, player, rand) : findUndergroundSpawn(slevel, player, rand);
                     if (spawnPos != null && !isBlockedBiome(slevel, spawnPos)) {
                        AABB nearbyBox = new AABB(spawnPos).inflate(96.0, 48.0, 96.0);
                        int existing = slevel.getEntitiesOfClass(OmukadeEntity.class, nearbyBox, Entity::isAlive).size();
                        if (existing >= 1) {
                           return;
                        }

                        if (spawnOmukade(slevel, spawnPos)) {
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean hasActiveOmukadeNearAnyPlayer(ServerLevel level, List<ServerPlayer> players) {
      for (ServerPlayer player : players) {
         AABB checkBox = new AABB(player.blockPosition()).inflate(160.0, 64.0, 160.0);
         if (!level.getEntitiesOfClass(OmukadeEntity.class, checkBox, Entity::isAlive).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static BlockPos findUndergroundSpawn(ServerLevel level, ServerPlayer player, RandomSource random) {
      for (int attempt = 0; attempt < 8; attempt++) {
         BlockPos base = randomRingPos(player, random);
         int topY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, base.getX(), base.getZ());
         int startY = Math.min(topY - 4, Math.max(player.blockPosition().getY() + 10, level.getSeaLevel() - 4));
         int minY = Math.max(level.getMinY() + 12, Math.min(player.blockPosition().getY() - 26, level.getSeaLevel() - 24));

         for (int y = startY; y >= minY; y--) {
            BlockPos pos = new BlockPos(base.getX(), y, base.getZ());
            if (isValidUndergroundPatrolSpawn(level, pos)) {
               return pos;
            }
         }
      }

      return null;
   }

   private static BlockPos findSurfaceSpawn(ServerLevel level, ServerPlayer player, RandomSource random) {
      for (int attempt = 0; attempt < 8; attempt++) {
         BlockPos base = randomRingPos(player, random);
         int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, base.getX(), base.getZ());
         BlockPos pos = new BlockPos(base.getX(), y, base.getZ());
         if (isValidSurfacePatrolSpawn(level, pos)) {
            return pos;
         }
      }

      return null;
   }

   private static BlockPos randomRingPos(ServerPlayer player, RandomSource random) {
      double angle = random.nextDouble() * Math.PI * 2.0;
      double radius = 28.0 + random.nextDouble() * 44.0;
      int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
      int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
      return new BlockPos(x, player.blockPosition().getY(), z);
   }

   private static boolean isValidUndergroundPatrolSpawn(ServerLevel level, BlockPos pos) {
      if (pos.getY() > level.getSeaLevel() - 8) {
         return false;
      } else if (level.canSeeSky(pos)) {
         return false;
      } else {
         return level.getMaxLocalRawBrightness(pos) > 7 ? false : hasSolidGroundAndSpace(level, pos);
      }
   }

   private static boolean isValidSurfacePatrolSpawn(ServerLevel level, BlockPos pos) {
      if (pos.getY() < level.getSeaLevel() - 2) {
         return false;
      } else if (!level.canSeeSky(pos)) {
         return false;
      } else {
         return level.getMaxLocalRawBrightness(pos) < 8 ? false : hasSolidGroundAndSpace(level, pos);
      }
   }

   private static boolean hasSolidGroundAndSpace(ServerLevel level, BlockPos pos) {
      BlockPos below = pos.below();
      BlockState ground = level.getBlockState(below);
      return !ground.isAir() && !ground.getCollisionShape(level, below).isEmpty()
         ? level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir() && !level.getBlockState(below).getFluidState().isSource()
         : false;
   }

   private static boolean isBlockedBiome(ServerLevel level, BlockPos pos) {
      return level.getBiome(pos).is(OMUKADE_NOT_SPAWNABLE);
   }

   private static boolean spawnOmukade(ServerLevel level, BlockPos pos) {
      if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
         return false;
      } else if (ModEntities.OMUKADE.create(level, EntitySpawnReason.PATROL) instanceof OmukadeEntity omukade) {
         omukade.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
         omukade.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
         return level.addFreshEntity(omukade);
      } else {
         return false;
      }
   }

   private static boolean hasObtainArmorUnlockNearby(ServerLevel level, BlockPos spawnPos, ServerPlayer nearPlayer) {
      try {
         if (nearPlayer != null && playerHasObtainArmorAdvancement(nearPlayer)) {
            return true;
         }

         for (ServerPlayer p : level.players()) {
            try {
               if (p.distanceToSqr(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5) <= 4096.0 && playerHasObtainArmorAdvancement(p)) {
                  return true;
               }
            } catch (Throwable var6) {
            }
         }
      } catch (Throwable var7) {
      }

      return false;
   }

   private static boolean playerHasObtainArmorAdvancement(ServerPlayer player) {
      try {
         Identifier advancementId = Identifier.fromNamespaceAndPath("minecraft", "story/obtain_armor");
         PlayerAdvancements advancements = player.getAdvancements();
         AdvancementProgress progress = advancements.getOrStartProgress(player.level().getServer().getAdvancements().get(advancementId));
         return progress != null && progress.isDone();
      } catch (Throwable ignored) {
         return false;
      }
   }
}
