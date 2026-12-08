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
import net.minecraft.world.level.Level;

public class CombatRyuguMusicSync {
   private static final TagKey<EntityType<?>> COMBAT_TAG = TagKey.create(
      Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "initiate_ryugu_music")
   );
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if (level.dimension() == Level.END) {
         if ((tickCounter = (tickCounter + 1) % 20) == 0) {
            try {
               for (ServerPlayer player : level.players()) {
                  int aggroCount = 0;

                  try {
                     Iterator last = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(96.0)).iterator();

                     label110:
                     while (true) {
                        Mob mob;
                        while (true) {
                           if (!last.hasNext()) {
                              break label110;
                           }

                           mob = (Mob)last.next();
                           if (aggroCount >= 2) {
                              break label110;
                           }

                           if (mob != null && !mob.isRemoved()) {
                              EntityType<?> et = mob.getType();
                              if (et.builtInRegistryHolder().is(COMBAT_TAG)) {
                                 try {
                                    if (mob.getTarget() == null || !mob.getTarget().getUUID().equals(player.getUUID())) {
                                       break;
                                    }

                                    try {
                                       if (!mob.getSensing().hasLineOfSight(player)) {
                                          continue;
                                       }
                                    } catch (Throwable var8) {
                                    }

                                    aggroCount++;
                                 } catch (Throwable var9) {
                                    break;
                                 }
                              }
                           }
                        }

                        try {
                           if (mob.getLastHurtByMob() != null && mob.getLastHurtByMob().getUUID().equals(player.getUUID())) {
                              try {
                                 if (!mob.getSensing().hasLineOfSight(player)) {
                                    continue;
                                 }
                              } catch (Throwable var10) {
                              }

                              aggroCount++;
                           }
                        } catch (Throwable var11) {
                        }
                     }
                  } catch (Throwable var12) {
                  }

                  Boolean last = LAST_SENT.get(player.getUUID());
                  boolean previous = last != null && last;
                  boolean active = previous;
                  if (aggroCount >= 2) {
                     active = true;
                  } else if (aggroCount == 0) {
                     active = false;
                  }

                  if (last == null || last != active) {
                     LAST_SENT.put(player.getUUID(), active);
                     ServerPlayNetworking.send(player, new CombatRyuguMusicPayload(active));
                  }
               }
            } catch (Throwable var13) {
            }
         }
      }
   }
}
