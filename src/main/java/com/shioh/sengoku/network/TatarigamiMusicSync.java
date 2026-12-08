package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public class TatarigamiMusicSync {
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static int tickCounter = 0;
   private static final int INTERVAL = 20;
   private static final double RADIUS = 128.0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            for (ServerPlayer player : level.players()) {
               boolean active = false;

               try {
                  for (WitherBoss wither : level.getEntitiesOfClass(WitherBoss.class, player.getBoundingBox().inflate(128.0))) {
                     if (!wither.isRemoved()) {
                        try {
                           if (wither.isAlive()) {
                              active = true;
                              break;
                           }
                        } catch (Throwable var8) {
                        }
                     }
                  }
               } catch (Throwable var9) {
               }

               Boolean last = LAST_SENT.get(player.getUUID());
               if (last == null || last != active) {
                  LAST_SENT.put(player.getUUID(), active);

                  try {
                     sengokuFabric.LOGGER.info("[Music] Sending Tatarigami flag: {}", active);
                  } catch (Throwable var7) {
                  }

                  ServerPlayNetworking.send(player, new TatarigamiMusicPayload(active));
               }
            }
         } catch (Throwable var10) {
         }
      }
   }
}
