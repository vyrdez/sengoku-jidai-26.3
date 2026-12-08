package com.shioh.sengoku.spawn;

import com.shioh.sengoku.entity.UmiNyoboEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public class UmiNyoboSpawner {
   private static final int INTERVAL_TICKS = 840;
   private static final int MIN_SPAWNS_PER_INTERVAL = 1;
   private static final int MAX_SPAWNS_PER_INTERVAL = 1;
   private static final int MIN_RADIUS = 16;
   private static final int MAX_RADIUS = 48;
   private static final int MAX_PER_CHUNK = 1;
   private static final int MAX_NEARBY_AROUND_PLAYER = 3;
   private static final int MAX_SCAN_ABOVE_PLAYER = 24;
   private static final int MAX_SCAN_BELOW_PLAYER = 48;
   private static final TagKey<Block> ALLOWED_GROUND = TagKey.create(
      Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "umi_nyobo_spawnable_on")
   );
   private static final TagKey<Biome> ALLOWED_BIOMES = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "umi_nyobo_spawnable"));

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         try {
            if (level.dimension() != Level.END) {
               return;
            }

            ServerLevel slevel = level;
            long time = slevel.getGameTime();
            if (time % 840L != 0L) {
               return;
            }

            List<ServerPlayer> players = slevel.players();
            if (players.isEmpty()) {
               return;
            }

            RandomSource rand = slevel.getRandom();
            ServerPlayer player = players.get(rand.nextInt(players.size()));
            AABB nearbyBox = player.getBoundingBox().inflate(48.0, 48.0, 48.0);
            int nearbyExisting = slevel.getEntitiesOfClass(UmiNyoboEntity.class, nearbyBox, e -> true).size();
            if (nearbyExisting >= 3) {
               return;
            }

            int attempts = 1 + rand.nextInt(1);

            label74:
            for (int attempt = 0; attempt < attempts; attempt++) {
               double angle = rand.nextDouble() * Math.PI * 2.0;
               double radius = 16.0 + rand.nextDouble() * 32.0;
               int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
               int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
               int topY = slevel.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
               int scanTopY = Math.min(topY, player.blockPosition().getY() + 24);
               int minY = Math.max(slevel.getMinY() + 1, player.blockPosition().getY() - 48);
               boolean spawned = false;
               int y = scanTopY;

               while (y > minY) {
                  label84: {
                     BlockPos groundPos = new BlockPos(x, y, z);
                     if (slevel.getBlockState(groundPos).is(ALLOWED_GROUND)) {
                        Holder<Biome> biome = slevel.getBiome(groundPos);
                        if (biome.is(ALLOWED_BIOMES)) {
                           BlockPos spawnPos = groundPos.above();
                           boolean posClear = slevel.getBlockState(spawnPos).isAir() && slevel.getBlockState(spawnPos.above()).isAir();
                           if (posClear) {
                              int chunkX = spawnPos.getX() >> 4;
                              int chunkZ = spawnPos.getZ() >> 4;
                              AABB chunkBox = new AABB(chunkX << 4, 0.0, chunkZ << 4, (chunkX << 4) + 15, 256.0, (chunkZ << 4) + 15);
                              int existing = slevel.getEntitiesOfClass(UmiNyoboEntity.class, chunkBox, e -> true).size();
                              if (existing < 1 && ModEntities.UMI_NYOBO.create(slevel, EntitySpawnReason.NATURAL) instanceof Mob mob) {
                                 mob.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, (float)(rand.nextDouble() * 360.0), 0.0F);
                                 mob.finalizeSpawn(slevel, slevel.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                                 slevel.addFreshEntity(mob);
                                 spawned = true;
                              }
                              break label84;
                           }
                        }
                     }

                     y--;
                     continue;
                  }

                  if (spawned) {
                     return;
                  }
                  continue label74;
               }
               break;
            }
         } catch (Throwable var32) {
         }
      }));
   }
}
