package com.shioh.sengoku.event;

import net.minecraft.world.entity.EntityTypes;


import java.util.Random;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class RavagerSurfaceSpawnHandler {
   private static final Random RANDOM = new Random();
   private static final int CHECK_INTERVAL = 2400;
   private static final double SPAWN_CHANCE = 0.6;
   private static final int MIN_PLAYER_DISTANCE = 24;
   private static final int MAX_PLAYER_DISTANCE = 128;

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         if (server.getTickCount() % 2400 == 0) {
            server.getAllLevels().forEach(level -> {
               if (level.dimension() == Level.OVERWORLD) {
                  trySpawnRavager(level);
               }
            });
         }
      });
   }

   private static void trySpawnRavager(ServerLevel level) {
      if (!(RANDOM.nextDouble() > 0.6)) {
         if (!level.players().isEmpty()) {
            ServerPlayer randomPlayer = (ServerPlayer)level.players().get(RANDOM.nextInt(level.players().size()));
            if (!randomPlayer.isSpectator()) {
               if (playerHasObtainArmorAdvancement(randomPlayer)) {
                  for (int attempt = 0; attempt < 10; attempt++) {
                     int offsetX = 24 + RANDOM.nextInt(104);
                     int offsetZ = 24 + RANDOM.nextInt(104);
                     if (RANDOM.nextBoolean()) {
                        offsetX = -offsetX;
                     }

                     if (RANDOM.nextBoolean()) {
                        offsetZ = -offsetZ;
                     }

                     int x = (int)randomPlayer.getX() + offsetX;
                     int z = (int)randomPlayer.getZ() + offsetZ;
                     if (!level.hasChunk(x >> 4, z >> 4)) {
                        continue;
                     }
                     int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                     BlockPos spawnPos = new BlockPos(x, y, z);
                     if (isValidBeachSpawn(level, spawnPos)) {
                        spawnRavager(level, spawnPos);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isValidBeachSpawn(ServerLevel level, BlockPos pos) {
      if (!level.getBiome(pos).is(BiomeTags.IS_BEACH)) {
         return false;
      }

      BlockPos groundPos = pos.below();
      return level.getBlockState(groundPos).isSolidRender() && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
   }

   private static void spawnRavager(ServerLevel level, BlockPos pos) {
      Ravager ravager = (Ravager)EntityTypes.RAVAGER.create(level, EntitySpawnReason.EVENT);
      if (ravager != null) {
         ravager.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, RANDOM.nextFloat() * 360.0F, 0.0F);
         ravager.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
         level.addFreshEntity(ravager);
      }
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
