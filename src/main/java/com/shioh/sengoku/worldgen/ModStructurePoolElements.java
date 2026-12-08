package com.shioh.sengoku.worldgen;

import com.mojang.serialization.MapCodec;
import com.shioh.sengoku.sengokuFabric;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;

public class ModStructurePoolElements {
   public static final StructurePoolElementType<TerrainFillingPoolElement> TERRAIN_FILLING = register("terrain_filling", TerrainFillingPoolElement.CODEC);
   public static final StructurePoolElementType<TerrainFillingWithWaterPoolElement> TERRAIN_FILLING_WITH_WATER = register(
      "terrain_filling_with_water", TerrainFillingWithWaterPoolElement.CODEC
   );
   public static final StructurePoolElementType<AdjustableBeardPoolElement> ADJUSTABLE_BEARD_POOL_ELEMENT = register(
      "adjustable_beard_pool_element", AdjustableBeardPoolElement.CODEC
   );
   public static final StructurePoolElementType<TerrainAdaptationOverridePoolElement> TERRAIN_ADAPTATION_OVERRIDE = register(
      "terrain_adaptation_override", TerrainAdaptationOverridePoolElement.CODEC
   );

   private static <P extends StructurePoolElement> StructurePoolElementType<P> register(String name, MapCodec<P> codec) {
      return (StructurePoolElementType<P>)Registry.register(
         BuiltInRegistries.STRUCTURE_POOL_ELEMENT, Identifier.fromNamespaceAndPath("sengoku", name), (StructurePoolElementType)() -> codec
      );
   }

   public static void init() {
      sengokuFabric.LOGGER.info("Registering custom structure pool elements for sengoku");
   }
}
