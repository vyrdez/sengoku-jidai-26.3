package com.shioh.sengoku.network;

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
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

public class RaidMusicSync {
   private static final Map<UUID, Integer> LAST_SENT = new HashMap<>();
   private static final Map<UUID, Integer> LAST_VICTORY_RAID = new HashMap<>();
   private static int tickCounter = 0;

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            for (ServerPlayer player : level.players()) {
               int state = 0;

               try {
                  Raid raid = level.getRaidAt(player.blockPosition());
                  if (raid != null) {
                     if (raid.isVictory()) {
                        boolean insideVillage = false;

                        try {
                           Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
                           StructureManager structureManager = level.structureManager();
                           TagKey<Structure> VILLAGE_TAG = TagKey.create(Registries.STRUCTURE, Identifier.parse("minecraft:village_music"));

                           for (Holder<Structure> holder : structureRegistry.getTagOrEmpty(VILLAGE_TAG)) {
                              Structure structure = (Structure)holder.value();
                              StructureStart start = structureManager.getStructureAt(player.blockPosition(), structure);
                              if (start != null && start.isValid() && start.getBoundingBox().isInside(player.blockPosition())) {
                                 insideVillage = true;
                                 break;
                              }
                           }

                           if (!insideVillage) {
                              String[] vanillaVillages = new String[]{
                                 "minecraft:village_plains",
                                 "minecraft:village_desert",
                                 "minecraft:village_savanna",
                                 "minecraft:village_snowy",
                                 "minecraft:village_taiga",
                                 "minecraft:village_jungle",
                                 "minecraft:village_bamboo"
                              };

                              for (String id : vanillaVillages) {
                                 Identifier rl = Identifier.parse(id);
                                 Structure structure = structureRegistry.getValue(rl);
                                 if (structure != null) {
                                    StructureStart start = structureManager.getStructureAt(player.blockPosition(), structure);
                                    if (start != null && start.isValid() && start.getBoundingBox().isInside(player.blockPosition())) {
                                       insideVillage = true;
                                       break;
                                    }
                                 }
                              }
                           }
                        } catch (Throwable var17) {
                        }

                        if (insideVillage) {
                           int raidId = level.getRaids().getId(raid).orElse(System.identityHashCode(raid));
                           Integer lastRaid = LAST_VICTORY_RAID.get(player.getUUID());
                           if (lastRaid != null && lastRaid == raidId) {
                              state = 0;
                           } else {
                              state = 2;
                              LAST_VICTORY_RAID.put(player.getUUID(), raidId);
                           }
                        } else if (raid.isActive()) {
                           state = 1;
                        }
                     } else if (raid.isActive()) {
                        state = 1;
                     }
                  }

                  if (state == 0) {
                     AABB box = player.getBoundingBox().inflate(96.0);

                     for (Raider raider : level.getEntitiesOfClass(Raider.class, box)) {
                        if (raider != null && raider.hasActiveRaid()) {
                           state = 1;
                           break;
                        }
                     }
                  }
               } catch (Throwable var18) {
               }

               Integer last = LAST_SENT.get(player.getUUID());
               if (last == null || last != state) {
                  LAST_SENT.put(player.getUUID(), state);
                  ServerPlayNetworking.send(player, new RaidMusicPayload(state));
               }
            }
         } catch (Throwable var19) {
         }
      }
   }
}
