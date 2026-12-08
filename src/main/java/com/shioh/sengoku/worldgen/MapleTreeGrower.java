package com.shioh.sengoku.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public class MapleTreeGrower {
   public static final ResourceKey<Feature> MAPLE_TREE = ResourceKey.create(
      Registries.FEATURE, Identifier.fromNamespaceAndPath("minecraft", "maple_tree")
   );
   public static final TreeGrower MAPLE = new TreeGrower(
      "maple", WeightedList.of(MAPLE_TREE), WeightedList.of(), WeightedList.of(), MAPLE_TREE
   );
}
