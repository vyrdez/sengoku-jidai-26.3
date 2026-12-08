package com.shioh.sengoku.spawn;

import com.shioh.sengoku.entity.GakiEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public class GakiSpawner {
   private static final int INTERVAL_TICKS = 120;
   private static final int MIN_SPAWNS_PER_INTERVAL = 1;
   private static final int MAX_SPAWNS_PER_INTERVAL = 2;
   private static final int MIN_RADIUS = 18;
   private static final int MAX_RADIUS = 48;
   private static final int MAX_PER_CHUNK = 3;
   private static final int MAX_NEARBY_AROUND_PLAYER = 10;
   private static final int MAX_SCAN_ABOVE_PLAYER = 24;
   private static final int MAX_SCAN_BELOW_PLAYER = 48;
   private static final int REPEL_RADIUS = 6;
   private static final TagKey<Block> ALLOWED_GROUND = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "gaki_spawnable_on"));
   private static final TagKey<Block> REPELLED_BY = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "gaki_repelled_by"));

   private static boolean isRepelled(ServerLevel level, BlockPos pos) {
      MutableBlockPos mut = new MutableBlockPos();

      for (int dx = -6; dx <= 6; dx++) {
         for (int dy = -6; dy <= 6; dy++) {
            for (int dz = -6; dz <= 6; dz++) {
               mut.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
               if (level.getBlockState(mut).is(REPELLED_BY)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         try {
            if (level.dimension() != Level.NETHER) {
               return;
            }

            ServerLevel slevel = level;
            long time = slevel.getGameTime();
            if (time % 120L != 0L) {
               return;
            }

            List<ServerPlayer> players = slevel.getPlayers(p -> true);
            if (players.isEmpty()) {
               return;
            }

            RandomSource rand = slevel.getRandom();
            ServerPlayer player = players.get(rand.nextInt(players.size()));
            AABB nearbyBox = player.getBoundingBox().inflate(48.0, 48.0, 48.0);
            int nearbyExisting = slevel.getEntitiesOfClass(GakiEntity.class, nearbyBox, e -> true).size();
            if (nearbyExisting >= 10) {
               return;
            }

            int attempts = 1 + rand.nextInt(2);

            label74:
            for (int attempt = 0; attempt < attempts; attempt++) {
               double angle = rand.nextDouble() * Math.PI * 2.0;
               double radius = 18.0 + rand.nextDouble() * 30.0;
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
                        BlockPos spawnPos = groundPos.above();
                        boolean posClear = slevel.getBlockState(spawnPos).isAir() && slevel.getBlockState(spawnPos.above()).isAir();
                        if (posClear && !isRepelled(slevel, spawnPos)) {
                           int chunkX = spawnPos.getX() >> 4;
                           int chunkZ = spawnPos.getZ() >> 4;
                           AABB chunkBox = new AABB(chunkX << 4, 0.0, chunkZ << 4, (chunkX << 4) + 15, 256.0, (chunkZ << 4) + 15);
                           int existing = slevel.getEntitiesOfClass(GakiEntity.class, chunkBox, e -> true).size();
                           if (existing < 3 && ModEntities.GAKI.create(slevel, EntitySpawnReason.NATURAL) instanceof Mob mob) {
                              mob.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, (float)(rand.nextDouble() * 360.0), 0.0F);
                              mob.finalizeSpawn(slevel, slevel.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                              slevel.addFreshEntity(mob);
                              spawned = true;
                           }
                           break label84;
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
         } catch (Throwable var31) {
         }
      }));
   }
}
