package com.shioh.sengoku.worldgen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.FeaturePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;

public final class TerrainAdaptationOverrideResolver {
   private static final String OVERRIDE_FIELD = "override_terrain_adaptation";
   private static final String NATIVE_FIELD = "terrain_adaptation";
   private static final ConcurrentHashMap<StructurePoolElement, Optional<TerrainAdjustment>> OVERRIDE_CACHE = new ConcurrentHashMap<>();

   private TerrainAdaptationOverrideResolver() {
   }

   public static TerrainAdjustment resolveOrDefault(StructurePoolElement element, TerrainAdjustment fallback) {
      return resolve(element).orElse(fallback);
   }

   public static Optional<TerrainAdjustment> resolve(StructurePoolElement element) {
      if (element == null) {
         return Optional.empty();
      }
      if (element instanceof TerrainAdaptationOverrideSettings settings) {
         Optional<TerrainAdjustment> override = settings.getTerrainAdjustmentOverride();
         if (override.isPresent()) {
            return override;
         }
      }

      Class<?> cls = element.getClass();
      if (cls == SinglePoolElement.class || cls == EmptyPoolElement.class || cls == FeaturePoolElement.class) {
         return Optional.empty();
      }

      return OVERRIDE_CACHE.computeIfAbsent(
         element,
         e -> StructurePoolElement.CODEC.encodeStart(JsonOps.INSTANCE, e).result().flatMap(TerrainAdaptationOverrideResolver::findOverride)
      );
   }

   private static Optional<TerrainAdjustment> findOverride(JsonElement element) {
      if (element != null && !element.isJsonNull()) {
         if (element.isJsonObject()) {
            JsonObject jsonObject = element.getAsJsonObject();
            Optional<TerrainAdjustment> directOverride = parseField(jsonObject, "override_terrain_adaptation")
               .or(() -> parseField(jsonObject, "terrain_adaptation"));
            if (directOverride.isPresent()) {
               return directOverride;
            }

            for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
               Optional<TerrainAdjustment> nestedOverride = findOverride(entry.getValue());
               if (nestedOverride.isPresent()) {
                  return nestedOverride;
               }
            }

            return Optional.empty();
         } else {
            if (element.isJsonArray()) {
               for (JsonElement child : element.getAsJsonArray()) {
                  Optional<TerrainAdjustment> nestedOverride = findOverride(child);
                  if (nestedOverride.isPresent()) {
                     return nestedOverride;
                  }
               }
            }

            return Optional.empty();
         }
      } else {
         return Optional.empty();
      }
   }

   private static Optional<TerrainAdjustment> parseField(JsonObject jsonObject, String fieldName) {
      if (!jsonObject.has(fieldName)) {
         return Optional.empty();
      }

      JsonElement value = jsonObject.get(fieldName);
      return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
         ? TerrainAdjustment.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(value.getAsString())).result()
         : Optional.empty();
   }
}
