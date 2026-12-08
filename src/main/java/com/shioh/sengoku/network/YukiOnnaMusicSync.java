package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class YukiOnnaMusicSync {
   public static final Identifier CHANNEL = sengokuFabric.asId("yuki_onna_music");
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            for (ServerPlayer player : level.players()) {
               boolean active = false;

               try {
                  for (YukiOnnaEntity e : level.getEntitiesOfClass(YukiOnnaEntity.class, player.getBoundingBox().inflate(96.0), ex -> !ex.isRemoved())) {
                     if (e.getTarget() != null) {
                        active = true;
                        break;
                     }

                     if (e.getStalkingTargetUuid().filter(uuid -> uuid.equals(player.getUUID())).isPresent()) {
                        active = true;
                        break;
                     }
                  }
               } catch (Throwable var7) {
               }

               Boolean last = LAST_SENT.get(player.getUUID());
               if (last == null || last != active) {
                  LAST_SENT.put(player.getUUID(), active);
                  ServerPlayNetworking.send(player, new YukiOnnaMusicPayload(active));
               }
            }
         } catch (Throwable var8) {
         }
      }
   }
}
