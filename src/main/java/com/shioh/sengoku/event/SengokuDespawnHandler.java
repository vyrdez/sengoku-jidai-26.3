package com.shioh.sengoku.event;

import com.shioh.sengoku.entity.YukiOnnaEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class SengokuDespawnHandler {
   private static final int DESPAWN_CHECK_INTERVAL_TICKS = 100;
   private static final double DESPAWN_SEARCH_RADIUS = 256.0;

   private SengokuDespawnHandler() {
   }

   public static void register() {
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         if (server.getTickCount() % 100 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
               if (level.dimension() == Level.OVERWORLD) {
                  tickGiantDespawn(level);
                  tickYukiOnnaDespawn(level);
               }
            }
         }
      });
   }

   private static void tickGiantDespawn(ServerLevel level) {
      long time = level.getDefaultClockTime() % 24000L;
      boolean isNight = time >= 13000L && time <= 23000L;
      if (!isNight) {
         List<AABB> searchAreas = buildSearchAreas(level);
         if (!searchAreas.isEmpty()) {
            for (AABB area : searchAreas) {
               for (Giant giant : level.getEntitiesOfClass(
                  Giant.class,
                  area,
                  giantx -> !giantx.isPersistenceRequired() && !giantx.entityTags().contains("brain") && !giantx.entityTags().contains("finale")
               )) {
                  giant.discard();
               }
            }
         }
      }
   }

   private static void tickYukiOnnaDespawn(ServerLevel level) {
      if (!level.isRaining()) {
         List<AABB> searchAreas = buildSearchAreas(level);
         if (!searchAreas.isEmpty()) {
            for (AABB area : searchAreas) {
               for (YukiOnnaEntity yuki : level.getEntitiesOfClass(YukiOnnaEntity.class, area, yukix -> yukix.entityTags().contains("yuki_natural"))) {
                  yuki.discard();
               }
            }
         }
      }
   }

   private static List<AABB> buildSearchAreas(ServerLevel level) {
      List<AABB> areas = new ArrayList<>();

      for (ServerPlayer player : level.players()) {
         areas.add(player.getBoundingBox().inflate(256.0));
      }

      BlockPos spawnPos = level.getRespawnData().pos();
      if (level.isLoaded(spawnPos)) {
         areas.add(new AABB(spawnPos).inflate(256.0));
      }

      return areas;
   }
}
