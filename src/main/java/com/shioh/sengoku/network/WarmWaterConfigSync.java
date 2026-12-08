package com.shioh.sengoku.network;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.SengokuConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class WarmWaterConfigSync {
   public static final Identifier CHANNEL = sengokuFabric.asId("warm_water_config");
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         boolean enabled = SengokuConfig.getInstance().warmWaterEnabled;

         try {
            for (ServerPlayer player : level.players()) {
               UUID id = player.getUUID();
               Boolean last = LAST_SENT.get(id);
               if (last == null || last != enabled) {
                  LAST_SENT.put(id, enabled);
                  ServerPlayNetworking.send(player, new WarmWaterConfigPayload(enabled));
               }
            }
         } catch (Throwable var6) {
         }
      }
   }
}
