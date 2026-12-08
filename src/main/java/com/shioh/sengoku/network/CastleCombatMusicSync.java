package com.shioh.sengoku.network;

import com.shioh.sengoku.entity.WarlordEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class CastleCombatMusicSync {
   private static final TagKey<Structure> CASTLE_TAG = TagKey.create(Registries.STRUCTURE, Identifier.parse("minecraft:castle_music"));
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static final TagKey<EntityType<?>> TAKEDA_TAG = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:takeda_clan"));
   private static final TagKey<EntityType<?>> SATOMI_TAG = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:satomi_clan"));
   private static final TagKey<EntityType<?>> KOBAYAKAWA_TAG = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:kobayakawa_clan"));
   private static int tickCounter = 0;
   private static final int INTERVAL = 20;
   private static final double SEARCH_RADIUS = 48.0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            StructureManager structureManager = level.structureManager();

            for (ServerPlayer player : level.players()) {
               boolean insideCastle = false;

               try {
                  for (Holder<Structure> holder : structureRegistry.getTagOrEmpty(CASTLE_TAG)) {
                     Structure structure = (Structure)holder.value();
                     StructureStart start = structureManager.getStructureAt(player.blockPosition(), structure);
                     if (start != null && start.isValid() && start.getBoundingBox().isInside(player.blockPosition())) {
                        insideCastle = true;
                        break;
                     }
                  }
               } catch (Throwable var14) {
               }

               boolean combatActive = false;
               if (insideCastle) {
                  try {
                     boolean warlordActive = false;

                     for (WarlordEntity w : level.getEntitiesOfClass(WarlordEntity.class, player.getBoundingBox().inflate(96.0))) {
                        try {
                           if (!w.isRemoved() && w.isMusicActive()) {
                              warlordActive = true;
                              break;
                           }
                        } catch (Throwable var17) {
                        }
                     }

                     if (!warlordActive) {
                        int hostileCount = 0;

                        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(48.0))) {
                           try {
                              if (mob instanceof Monster && !mob.isAlliedTo(player)) {
                                 boolean isAllowed = false;
                                 if (mob instanceof AbstractIllager) {
                                    isAllowed = true;
                                 } else {
                                    EntityType<?> et = mob.getType();

                                    try {
                                       if (et.builtInRegistryHolder().is(TAKEDA_TAG) || et.builtInRegistryHolder().is(SATOMI_TAG) || et.builtInRegistryHolder().is(KOBAYAKAWA_TAG)) {
                                          isAllowed = true;
                                       }
                                    } catch (Throwable var15) {
                                    }
                                 }

                                 if (isAllowed && (mob.getTarget() == player || mob.getLastHurtByMob() == player)) {
                                    hostileCount++;
                                 }
                              }
                           } catch (Throwable var16) {
                           }
                        }

                        Boolean last = LAST_SENT.get(player.getUUID());
                        boolean currentlyActive = last != null && last;
                        if (currentlyActive) {
                           combatActive = hostileCount > 0;
                        } else {
                           combatActive = hostileCount >= 2;
                        }
                     }
                  } catch (Throwable var18) {
                  }
               }

               Boolean last = LAST_SENT.get(player.getUUID());
               if (last == null || last != combatActive) {
                  LAST_SENT.put(player.getUUID(), combatActive);
                  ServerPlayNetworking.send(player, new CastleCombatMusicPayload(combatActive));
               }
            }
         } catch (Throwable var19) {
         }
      }
   }
}
