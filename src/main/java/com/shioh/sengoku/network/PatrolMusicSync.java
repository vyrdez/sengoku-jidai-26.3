package com.shioh.sengoku.network;

import java.util.HashMap;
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

public class PatrolMusicSync {
   private static final TagKey<EntityType<?>> RONIN_TAG = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("minecraft:initiate_ronin_music"));
   private static final TagKey<EntityType<?>> RONIN_ELITE_TAG = TagKey.create(
      Registries.ENTITY_TYPE, Identifier.parse("minecraft:initiate_ronin_music_elite")
   );
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static final Map<UUID, Integer> AGGRO_HOLD_TICKS = new HashMap<>();
   private static final int AGGRO_HOLD_DURATION = 60;
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         for (ServerPlayer player : level.players()) {
            boolean insideCastle = CastleMusicSync.isInsideCastle(player.getUUID());
            if (insideCastle) {
               AGGRO_HOLD_TICKS.put(player.getUUID(), 0);
               Boolean last = LAST_SENT.get(player.getUUID());
               if (last == null || last) {
                  LAST_SENT.put(player.getUUID(), false);
                  ServerPlayNetworking.send(player, new PatrolMusicPayload(false));
               }
            } else {
               int aggroCount = 0;
               boolean eliteTriggered = false;

               for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(96.0))) {
                  if (!mob.isRemoved() && mob.isAlive()) {
                     boolean isNormal = mob.getType().builtInRegistryHolder().is(RONIN_TAG);
                     boolean isElite = mob.getType().builtInRegistryHolder().is(RONIN_ELITE_TAG);
                     if (isNormal || isElite) {
                        boolean isAggro = false;

                        try {
                           if (mob.getTarget() != null && mob.getTarget().getUUID().equals(player.getUUID())) {
                              try {
                                 if (mob.getSensing().hasLineOfSight(player)) {
                                    isAggro = true;
                                 }
                              } catch (Throwable var14) {
                              }
                           }
                        } catch (Throwable var15) {
                        }

                        try {
                           if (mob.getLastHurtByMob() != null && mob.getLastHurtByMob().getUUID().equals(player.getUUID())) {
                              isAggro = true;
                           }
                        } catch (Throwable var13) {
                        }

                        try {
                           if (player.getLastHurtByMob() != null && player.getLastHurtByMob().getUUID().equals(mob.getUUID())) {
                              isAggro = true;
                           }
                        } catch (Throwable var12) {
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
                  }
               }

               Boolean last = LAST_SENT.get(player.getUUID());
               boolean previous = last != null && last;
               boolean active = previous;
               if (eliteTriggered) {
                  active = true;
               } else if (aggroCount >= 3) {
                  active = true;
               } else if (aggroCount == 0) {
                  active = false;
               }

               int holdTicks = AGGRO_HOLD_TICKS.getOrDefault(player.getUUID(), 0);
               if (active) {
                  holdTicks = 60;
               } else if (holdTicks > 0) {
                  holdTicks -= 20;
               }

               AGGRO_HOLD_TICKS.put(player.getUUID(), Math.max(0, holdTicks));
               active = active || holdTicks > 0;
               if (last == null || last != active) {
                  LAST_SENT.put(player.getUUID(), active);
                  ServerPlayNetworking.send(player, new PatrolMusicPayload(active));
               }
            }
         }

         AGGRO_HOLD_TICKS.keySet().removeIf(uuid -> level.getServer().getPlayerList().getPlayer(uuid) == null);
         LAST_SENT.keySet().removeIf(uuid -> level.getServer().getPlayerList().getPlayer(uuid) == null);
      }
   }
}
