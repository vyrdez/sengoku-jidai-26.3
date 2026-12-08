package com.shioh.sengoku.registry;

import com.mojang.serialization.MapCodec;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.worldgen.feature.FlowerFeature;
import com.shioh.sengoku.worldgen.feature.LargeAmethystDripstoneFeature;
import com.shioh.sengoku.worldgen.feature.NetherForestVegetationFeature;
import com.shioh.sengoku.worldgen.feature.RandomPatchFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class SengokuFeatures {
   public static MapCodec<LargeAmethystDripstoneFeature> LARGE_AMETHYST_DRIPSTONE;
   public static MapCodec<RandomPatchFeature> RANDOM_PATCH;
   public static MapCodec<FlowerFeature> FLOWER;
   public static MapCodec<NetherForestVegetationFeature> NETHER_FOREST_VEGETATION;

   public static void register() {
      LARGE_AMETHYST_DRIPSTONE = Registry.register(
         BuiltInRegistries.FEATURE_TYPE, sengokuFabric.asId("large_amethyst_dripstone"), LargeAmethystDripstoneFeature.CODEC
      );
      RANDOM_PATCH = Registry.register(
         BuiltInRegistries.FEATURE_TYPE, sengokuFabric.asId("random_patch"), RandomPatchFeature.CODEC
      );
      FLOWER = Registry.register(
         BuiltInRegistries.FEATURE_TYPE, sengokuFabric.asId("flower"), FlowerFeature.CODEC
      );
      NETHER_FOREST_VEGETATION = Registry.register(
         BuiltInRegistries.FEATURE_TYPE, sengokuFabric.asId("nether_forest_vegetation"), NetherForestVegetationFeature.CODEC
      );
   }
}
