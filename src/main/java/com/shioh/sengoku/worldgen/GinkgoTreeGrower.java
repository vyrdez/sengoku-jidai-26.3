package com.shioh.sengoku.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public class GinkgoTreeGrower {
   public static final ResourceKey<Feature> GINKGO_TREE = ResourceKey.create(
      Registries.FEATURE, Identifier.fromNamespaceAndPath("minecraft", "ginkgo_tree")
   );
   public static final TreeGrower GINKGO = new TreeGrower(
      "ginkgo", WeightedList.of(GINKGO_TREE), WeightedList.of(), WeightedList.of(), GINKGO_TREE
   );
}
