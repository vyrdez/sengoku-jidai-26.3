package com.shioh.sengoku.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class CastleMusicSync {
   private static final TagKey<Structure> CASTLE_TAG = TagKey.create(Registries.STRUCTURE, Identifier.parse("minecraft:castle_music"));
   private static final Map<UUID, Boolean> LAST_SENT = new HashMap<>();
   private static final Map<UUID, Boolean> CASTLE_STATE = new HashMap<>();
   private static final int EXIT_PADDING = 32;
   private static int tickCounter = 0;

   public static boolean isInsideCastle(UUID playerId) {
      return CASTLE_STATE.getOrDefault(playerId, false);
   }

   private static boolean isInsideInflatedStart(StructureManager structureManager, Structure structure, BlockPos pos, int padding) {
      SectionPos center = SectionPos.of(pos);
      int chunkRadius = (padding >> 4) + 2;

      for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
         for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
            for (StructureStart start : structureManager.startsForStructure(center.x() + dx, center.z() + dz, structure)) {
               if (start.isValid() && start.getBoundingBox().inflatedBy(padding).isInside(pos)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static void serverTick(ServerLevel level) {
      if ((tickCounter = (tickCounter + 1) % 20) == 0) {
         try {
            Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            StructureManager structureManager = level.structureManager();

            for (ServerPlayer player : level.players()) {
               boolean isDay = level.getDefaultClockTime() % 24000L < 12000L;
               boolean currentlyInCastle = CASTLE_STATE.getOrDefault(player.getUUID(), false);
               boolean insideCastle = false;

               try {
                  for (Holder<Structure> holder : structureRegistry.getTagOrEmpty(CASTLE_TAG)) {
                     Structure structure = (Structure)holder.value();
                     if (currentlyInCastle) {
                        if (isInsideInflatedStart(structureManager, structure, player.blockPosition(), 32)) {
                           insideCastle = true;
                           break;
                        }
                     } else {
                        StructureStart start = structureManager.getStructureAt(player.blockPosition(), structure);
                        if (start != null && start.isValid() && start.getBoundingBox().isInside(player.blockPosition())) {
                           insideCastle = true;
                           break;
                        }
                     }
                  }
               } catch (Throwable var12) {
               }

               CASTLE_STATE.put(player.getUUID(), insideCastle);
               boolean shouldPlayAmbient = insideCastle && isDay;
               Boolean last = LAST_SENT.get(player.getUUID());
               if (last == null || last != shouldPlayAmbient) {
                  LAST_SENT.put(player.getUUID(), shouldPlayAmbient);
                  ServerPlayNetworking.send(player, new CastleMusicPayload(shouldPlayAmbient));
               }
            }
         } catch (Throwable var13) {
         }
      }
   }
}
