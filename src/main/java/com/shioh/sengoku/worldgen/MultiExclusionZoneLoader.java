package com.shioh.sengoku.worldgen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone;

public class MultiExclusionZoneLoader {
   public static void applyAdditionalExclusionZones(StructurePlacement placement, JsonObject placementJson, RegistryAccess registryAccess) {
      if (placement instanceof MultiExclusionZoneHolder holder) {
         if (placementJson.has("additional_exclusion_zones")) {
            JsonElement additionalZonesElement = placementJson.get("additional_exclusion_zones");
            if (additionalZonesElement.isJsonArray()) {
               for (JsonElement zoneElement : additionalZonesElement.getAsJsonArray()) {
                  if (zoneElement.isJsonObject()) {
                     JsonObject zoneObj = zoneElement.getAsJsonObject();
                     if (zoneObj.has("other_set")) {
                        String otherSetId = zoneObj.get("other_set").getAsString();
                        Identifier otherSetLocation = Identifier.parse(otherSetId);
                        int chunkCount = 1;
                        if (zoneObj.has("chunk_count")) {
                           chunkCount = zoneObj.get("chunk_count").getAsInt();
                        }

                        ResourceKey<StructureSet> key = ResourceKey.create(Registries.STRUCTURE_SET, otherSetLocation);

                        try {
                           Optional<Reference<StructureSet>> structureSetHolder = registryAccess.lookupOrThrow(Registries.STRUCTURE_SET).get(key);
                           if (structureSetHolder.isPresent()) {
                              ExclusionZone zone = new ExclusionZone((Holder)structureSetHolder.get(), chunkCount);
                              holder.sengoku$addExclusionZone(zone);
                           }
                        } catch (Exception e) {
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void addExclusionZone(StructurePlacement placement, Holder<StructureSet> otherSet, int chunkCount) {
      if (placement instanceof MultiExclusionZoneHolder holder) {
         ExclusionZone zone = new ExclusionZone(otherSet, chunkCount);
         holder.sengoku$addExclusionZone(zone);
      }
   }
}
