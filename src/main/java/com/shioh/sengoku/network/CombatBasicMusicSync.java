package com.shioh.sengoku.network;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

public class CombatBasicMusicSync {
   private static final TagKey<EntityType<?>> COMBAT_TAG = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("minecraft:initiate_combat_music"));
   private static final TagKey<EntityType<?>> ELITE_COMBAT_TAG = TagKey.create(
      Registries.ENTITY_TYPE, Identifier.parse("minecraft:initiate_combat_music_elite")
   );
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         for (ServerPlayer player : level.players()) {
            int aggroCount = 0;
            boolean eliteTriggered = false;
            Iterator last = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(96.0)).iterator();

            label120:
            while (true) {
               boolean isNormal;
               boolean isElite;
               boolean isAggro;
               while (true) {
                  Mob mob;
                  while (true) {
                     if (!last.hasNext()) {
                        break label120;
                     }

                     mob = (Mob)last.next();
                     if (mob != null && !mob.isRemoved() && mob.isAlive()) {
                        isNormal = mob.getType().builtInRegistryHolder().is(COMBAT_TAG);
                        isElite = mob.getType().builtInRegistryHolder().is(ELITE_COMBAT_TAG);
                        if (isNormal || isElite) {
                           isAggro = false;

                           try {
                              if (mob.getTarget() == null || !mob.getTarget().getUUID().equals(player.getUUID())) {
                                 break;
                              }

                              try {
                                 if (!mob.getSensing().hasLineOfSight(player)) {
                                    continue;
                                 }
                              } catch (Throwable var11) {
                              }

                              isAggro = true;
                           } catch (Throwable var12) {
                           }
                           break;
                        }
                     }
                  }

                  try {
                     if (mob.getLastHurtByMob() == null || !mob.getLastHurtByMob().getUUID().equals(player.getUUID())) {
                        break;
                     }

                     try {
                        if (!mob.getSensing().hasLineOfSight(player)) {
                           continue;
                        }
                     } catch (Throwable var13) {
                     }

                     isAggro = true;
                  } catch (Throwable var14) {
                  }
                  break;
               }

               if (isAggro) {
                  if (isElite) {
                     eliteTriggered = true;
                     break;
                  }

                  if (isNormal) {
                     aggroCount++;
                  }
               }
            }

            Boolean lastx = LAST_SENT.get(player.getUUID());
            boolean previous = lastx != null && lastx;
            boolean active = previous;
            if (eliteTriggered) {
               active = true;
            } else if (aggroCount >= 3) {
               active = true;
            } else if (aggroCount == 0) {
               active = false;
            }

            if (lastx == null || lastx != active) {
               LAST_SENT.put(player.getUUID(), active);
               ServerPlayNetworking.send(player, new CombatBasicMusicPayload(active));
            }
         }

         LAST_SENT.keySet().removeIf(uuid -> level.getServer().getPlayerList().getPlayer(uuid) == null);
      }
   }
}
