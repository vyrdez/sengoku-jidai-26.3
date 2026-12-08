package com.shioh.sengoku.spawn;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.UmiInuEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public class UmiInuSpawner {
   private static final TagKey<Biome> UMI_INU_SPAWNABLE = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "umi_inu_spawnable"));
   private static final int INTERVAL_TICKS = 3600;
   private static final int MIN_SPAWNS_PER_INTERVAL = 1;
   private static final int MAX_SPAWNS_PER_INTERVAL = 2;
   private static final int MIN_RADIUS = 24;
   private static final int MAX_RADIUS = 80;
   private static final int MAX_NEARBY_AROUND_PLAYER = 2;
   private static final int MIN_WATER_DEPTH = 4;

   private UmiInuSpawner() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         try {
            if (level.dimension() != Level.OVERWORLD && level.dimension() != Level.END) {
               return;
            }

            ServerLevel slevel = level;
            if (slevel.getGameTime() % 3600L != 0L) {
               return;
            }

            trySpawn(slevel);
         } catch (Throwable var2) {
         }
      }));
   }

   private static void trySpawn(ServerLevel level) {
      if (level.getGameRules().get(GameRules.SPAWN_MOBS)) {
         List<ServerPlayer> players = level.getPlayers(p -> !p.isSpectator());
         if (!players.isEmpty()) {
            RandomSource rand = level.getRandom();
            ServerPlayer player = players.get(rand.nextInt(players.size()));
            AABB nearbyBox = player.getBoundingBox().inflate(80.0, 48.0, 80.0);
            int nearbyExisting = level.getEntitiesOfClass(UmiInuEntity.class, nearbyBox, Entity::isAlive).size();
            if (nearbyExisting < 2) {
               int attempts = 1 + rand.nextInt(2);

               for (int attempt = 0; attempt < attempts; attempt++) {
                  BlockPos spawnPos = findWaterSpawn(level, player, rand);
                  if (spawnPos != null && isSpawnableBiome(level, spawnPos)) {
                     boolean spawned = spawnUmiInu(level, spawnPos);
                     sengokuFabric.LOGGER.info("Umi Inu spawn attempt at {}: {}", spawnPos, spawned ? "SUCCESS" : "FAILED");
                  }
               }
            }
         }
      }
   }

   private static BlockPos findWaterSpawn(ServerLevel level, ServerPlayer player, RandomSource rand) {
      for (int attempt = 0; attempt < 20; attempt++) {
         double angle = rand.nextDouble() * Math.PI * 2.0;
         double radius = 24.0 + rand.nextDouble() * 56.0;
         int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
         int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
         int surfaceY = level.getHeight(Types.WORLD_SURFACE, x, z);
         BlockPos surface = new BlockPos(x, surfaceY - 1, z);
         if (level.getFluidState(surface).is(FluidTags.WATER)) {
            int floorY = surface.getY();

            for (int y = surface.getY(); y >= level.getMinY() + 2; y--) {
               BlockPos check = new BlockPos(x, y, z);
               if (!level.getFluidState(check).is(FluidTags.WATER)) {
                  floorY = y + 1;
                  break;
               }
            }

            int waterDepth = surface.getY() - floorY;
            if (waterDepth >= 4) {
               int spawnY = floorY + 1 + rand.nextInt(Math.max(1, waterDepth - 1));
               BlockPos spawnPos = new BlockPos(x, spawnY, z);
               if (level.getFluidState(spawnPos).is(FluidTags.WATER) && level.getFluidState(spawnPos.below()).is(FluidTags.WATER)) {
                  return spawnPos;
               }
            }
         }
      }

      return null;
   }

   private static boolean isSpawnableBiome(ServerLevel level, BlockPos pos) {
      return level.getBiome(pos).is(UMI_INU_SPAWNABLE);
   }

   private static boolean spawnUmiInu(ServerLevel level, BlockPos pos) {
      if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
         return false;
      } else if (ModEntities.UMI_INU.create(level, EntitySpawnReason.NATURAL) instanceof UmiInuEntity umiInu) {
         umiInu.snapTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
         umiInu.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
         return level.addFreshEntity(umiInu);
      } else {
         return false;
      }
   }
}
