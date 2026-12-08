package com.shioh.sengoku.worldgen;

import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone;

public class StructureExclusionZoneExample {
   public static void register() {
      ServerLifecycleEvents.SERVER_STARTING.register(StructureExclusionZoneExample::addExclusionZones);
   }

   private static void addExclusionZones(MinecraftServer server) {
      Registry<StructureSet> structureSetRegistry = server.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
      addMultipleExclusionZones(
         structureSetRegistry,
         "shioh:tree",
         new StructureExclusionZoneExample.ExclusionZoneConfig("shioh:outcast_villager", 3),
         new StructureExclusionZoneExample.ExclusionZoneConfig("shioh:castles", 3),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:villages", 8),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:desert_pyramids", 3),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:pillager_outposts", 5),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:jungle_temples", 2),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:swamp_huts", 2),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:igloos", 2)
      );
      addMultipleExclusionZones(
         structureSetRegistry,
         "shioh:outcast_villager",
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:pillager_outposts", 5),
         new StructureExclusionZoneExample.ExclusionZoneConfig("shioh:castles", 5)
      );
      addMultipleExclusionZones(structureSetRegistry, "shioh:castles", new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:pillager_outposts", 9));
      addMultipleExclusionZones(
         structureSetRegistry,
         "minecraft:woodland_mansions",
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:pillager_outposts", 5),
         new StructureExclusionZoneExample.ExclusionZoneConfig("minecraft:villages", 8)
      );
      addMultipleExclusionZones(structureSetRegistry, "shioh:yomilanterns", new StructureExclusionZoneExample.ExclusionZoneConfig("shioh:yomi_house", 2));
   }

   private static void addMultipleExclusionZones(
      Registry<StructureSet> registry, String structureSetId, StructureExclusionZoneExample.ExclusionZoneConfig... exclusionZones
   ) {
      Identifier structureSetLocation = Identifier.parse(structureSetId);
      ResourceKey<StructureSet> key = ResourceKey.create(Registries.STRUCTURE_SET, structureSetLocation);
      Optional<Reference<StructureSet>> structureSetHolder = registry.get(key);
      if (!structureSetHolder.isEmpty()) {
         StructureSet structureSet = (StructureSet)structureSetHolder.get().value();
         if (structureSet.placement() instanceof MultiExclusionZoneHolder holder) {
            for (StructureExclusionZoneExample.ExclusionZoneConfig config : exclusionZones) {
               Identifier otherSetLocation = Identifier.parse(config.otherSet);
               ResourceKey<StructureSet> otherKey = ResourceKey.create(Registries.STRUCTURE_SET, otherSetLocation);
               Optional<Reference<StructureSet>> otherSetHolder = registry.get(otherKey);
               if (otherSetHolder.isPresent()) {
                  ExclusionZone zone = new ExclusionZone((Holder)otherSetHolder.get(), config.chunkCount);
                  holder.sengoku$addExclusionZone(zone);
               }
            }
         }
      }
   }

   private record ExclusionZoneConfig(String otherSet, int chunkCount) {
   }
}
