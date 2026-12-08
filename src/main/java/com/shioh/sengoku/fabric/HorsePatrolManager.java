package com.shioh.sengoku.fabric;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.PatrolHorseAccess;
import java.lang.ref.WeakReference;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.Horse;

public final class HorsePatrolManager {
   private static final Set<HorsePatrolManager.HorseEntry> TRACKED = java.util.concurrent.ConcurrentHashMap.newKeySet();
   private static final long DESPAWN_TICKS = 1200L;
   private static final int CHECK_INTERVAL = 20;

   private HorsePatrolManager() {
   }

   public static void register() {
      sengokuFabric.LOGGER.info("HorsePatrolManager.register() called — registering hooks");
      ServerEntityEvents.ENTITY_LOAD.register((Load)(entity, world) -> {
         if (entity instanceof Horse horse) {
            try {
               if (horse instanceof PatrolHorseAccess pha) {
                  if (pha.sengoku$getNeedsDespawn()) {
                     long spawnTime = pha.sengoku$getPatrolSpawnTime();
                     if (TRACKED.stream().noneMatch(e -> e.getHorse() == horse)) {
                        track(horse, spawnTime);
                        sengokuFabric.LOGGER.info("Re-registered patrol horse from NBT: {}", horse.getStringUUID());
                     }
                  }
               } else if (horse.entityTags().contains("sengoku_needs_despawn") && TRACKED.stream().noneMatch(e -> e.getHorse() == horse)) {
                  track(horse, world.getGameTime());
                  sengokuFabric.LOGGER.info("Re-registered patrol horse from entity tag: {}", horse.getStringUUID());
               }
            } catch (Throwable var6) {
            }
         }
      });
      UseEntityCallback.EVENT.register((UseEntityCallback)(player, world, hand, entity, hitResult) -> {
         if (world.isClientSide()) {
            return InteractionResult.PASS;
         } else if (!(entity instanceof Horse horse)) {
            return InteractionResult.PASS;
         } else {
            boolean removed = TRACKED.removeIf(entry -> entry.getHorse() == horse);
            if (removed) {
               sengokuFabric.LOGGER.info("Player interacted with patrol horse — removed tracking: {}", horse.getStringUUID());
            }

            return InteractionResult.PASS;
         }
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         if (server.getTickCount() % 20 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
               long now = level.getGameTime();

               for (HorsePatrolManager.HorseEntry e : TRACKED) {
                  Horse horse = e.getHorse();
                  if (horse == null || horse.isRemoved()) {
                     TRACKED.remove(e);
                  } else if (horse.level() != level) {
                     continue;
                  } else if (horse.isVehicle()) {
                     e.lastMountedTick = now;
                  } else {
                     long unriddenFor = now - e.lastMountedTick;
                     if (unriddenFor > 1200L) {
                        sengokuFabric.LOGGER.info("Despawning unclaimed patrol horse {} after {} ticks unridden", horse.getStringUUID(), unriddenFor);
                        horse.discard();
                        TRACKED.remove(e);
                     }
                  }
               }
            }
         }
      });
   }

   public static void track(Horse horse, long gameTime) {
      if (horse != null) {
         TRACKED.add(new HorsePatrolManager.HorseEntry(horse, gameTime));
         sengokuFabric.LOGGER.info("Tracking patrol horse {} (startTick={})", horse.getStringUUID(), gameTime);
      }
   }

   public static void onPlayerInteracted(Horse horse) {
      boolean removed = TRACKED.removeIf(entry -> entry.getHorse() == horse);
      if (removed) {
         sengokuFabric.LOGGER.info("Player interaction cleared tracking for horse {}", horse == null ? "<null>" : horse.getStringUUID());
      }
   }

   private static final class HorseEntry {
      private final WeakReference<Horse> horseRef;
      private long lastMountedTick;

      HorseEntry(Horse horse, long startTick) {
         this.horseRef = new WeakReference<>(horse);
         this.lastMountedTick = startTick;
      }

      Horse getHorse() {
         return this.horseRef.get();
      }
   }
}
