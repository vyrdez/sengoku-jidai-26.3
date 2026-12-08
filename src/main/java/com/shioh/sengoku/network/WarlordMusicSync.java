package com.shioh.sengoku.network;

import com.shioh.sengoku.entity.WarlordEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class WarlordMusicSync {
   private static final Map<UUID, Integer> LAST_SENT = new HashMap<>();
   private static int tickCounter = 0;
   private static final int INTERVAL = 20;
   private static final double RADIUS = 96.0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            for (ServerPlayer player : level.players()) {
               int phase = 0;

               try {
                  for (WarlordEntity w : level.getEntitiesOfClass(WarlordEntity.class, player.getBoundingBox().inflate(96.0))) {
                     if (!w.isRemoved()) {
                        try {
                           int warlordPhase = w.getMusicPhase();
                           if (warlordPhase > phase) {
                              phase = warlordPhase;
                           }

                           if (phase >= 2) {
                              break;
                           }
                        } catch (Throwable var7) {
                        }
                     }
                  }
               } catch (Throwable var8) {
               }

               Integer last = LAST_SENT.get(player.getUUID());
               if (last == null || last != phase) {
                  LAST_SENT.put(player.getUUID(), phase);
                  ServerPlayNetworking.send(player, new WarlordMusicPayload(phase));
               }
            }
         } catch (Throwable var9) {
         }
      }
   }
}
