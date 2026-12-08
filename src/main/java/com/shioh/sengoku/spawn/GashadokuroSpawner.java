package com.shioh.sengoku.spawn;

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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public final class GashadokuroSpawner {
   private static final TagKey<Biome> GASHADOKURO_SPAWNABLE = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "gashadokuro_spawnable")
   );
   private static final int INTERVAL_TICKS = 1800;
   private static final int MIN_SPAWNS_PER_INTERVAL = 0;
   private static final int MAX_SPAWNS_PER_INTERVAL = 1;
   private static final int MIN_RADIUS = 28;
   private static final int MAX_RADIUS = 72;
   private static final int MAX_NEARBY_GASHADOKURO = 1;
   private static final int SINGLE_INSTANCE_CHECK_RADIUS = 160;

   private GashadokuroSpawner() {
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
         if (!slevel.isBrightOutside()) {
            List<ServerPlayer> players = slevel.getPlayers(playerx -> !playerx.isSpectator());
            if (!players.isEmpty()) {
               RandomSource rand = slevel.getRandom();
               ServerPlayer player = players.get(rand.nextInt(players.size()));
               if (!hasActiveGashadokuroNearAnyPlayer(slevel, players)) {
                  if (hasObtainArmorUnlockNearby(slevel, player.blockPosition(), player)) {
                     int attempts = 0 + rand.nextInt(2);

                     for (int attempt = 0; attempt < attempts; attempt++) {
                        BlockPos spawnPos = findSurfaceSpawn(slevel, player, rand);
                        if (spawnPos != null && isAllowedBiome(slevel, spawnPos)) {
                           AABB nearbyBox = new AABB(spawnPos).inflate(96.0, 48.0, 96.0);
                           int existing = slevel.getEntitiesOfClass(Giant.class, nearbyBox, Entity::isAlive).size();
                           if (existing >= 1) {
                              return;
                           }

                           if (spawnGashadokuro(slevel, spawnPos)) {
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean hasActiveGashadokuroNearAnyPlayer(ServerLevel level, List<ServerPlayer> players) {
      for (ServerPlayer player : players) {
         AABB checkBox = new AABB(player.blockPosition()).inflate(160.0, 64.0, 160.0);
         if (!level.getEntitiesOfClass(Giant.class, checkBox, Entity::isAlive).isEmpty()) {
            return true;
         }
      }

      return false;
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

   private static boolean isValidSurfacePatrolSpawn(ServerLevel level, BlockPos pos) {
      if (pos.getY() < level.getSeaLevel() - 2) {
         return false;
      } else if (!level.canSeeSky(pos)) {
         return false;
      } else {
         return level.getMaxLocalRawBrightness(pos) > 7 ? false : hasSolidGroundAndSpace(level, pos);
      }
   }

   private static boolean hasSolidGroundAndSpace(ServerLevel level, BlockPos pos) {
      BlockPos below = pos.below();
      BlockState ground = level.getBlockState(below);
      if (!ground.isAir() && !ground.getCollisionShape(level, below).isEmpty()) {
         for (int i = 0; i <= 12; i++) {
            if (!level.getBlockState(pos.above(i)).isAir()) {
               return false;
            }
         }

         return level.getBlockState(pos).isAir() && !level.getBlockState(below).getFluidState().isSource();
      } else {
         return false;
      }
   }

   private static boolean isAllowedBiome(ServerLevel level, BlockPos pos) {
      return level.getBiome(pos).is(GASHADOKURO_SPAWNABLE);
   }

   private static boolean spawnGashadokuro(ServerLevel level, BlockPos pos) {
      if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
         return false;
      } else if (EntityTypes.GIANT.create(level, EntitySpawnReason.NATURAL) instanceof Giant giant) {
         giant.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
         giant.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
         return level.addFreshEntity(giant);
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
         Identifier advancementId = Identifier.fromNamespaceAndPath("shioh", "main/man_without_equal");
         PlayerAdvancements advancements = player.getAdvancements();
         AdvancementProgress progress = advancements.getOrStartProgress(player.level().getServer().getAdvancements().get(advancementId));
         return progress != null && progress.isDone();
      } catch (Throwable ignored) {
         return false;
      }
   }
}
