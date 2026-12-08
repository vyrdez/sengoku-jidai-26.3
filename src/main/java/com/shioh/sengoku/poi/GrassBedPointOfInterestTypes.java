package com.shioh.sengoku.poi;

import com.google.common.collect.Sets;
import com.shioh.sengoku.block.GrassBedBlock;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public class GrassBedPointOfInterestTypes {
   public static void registerBedHeadAsPoiBlock(GrassBedBlock bedVariantBlock) {
      Set<BlockState> blockStates = bedVariantBlock.getStateDefinition()
         .getPossibleStates()
         .stream()
         .filter(blockState -> blockState.getValue(GrassBedBlock.PART) == BedPart.HEAD)
         .collect(Collectors.toSet());
      Reference<PoiType> holder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.get(PoiTypes.HOME).orElseThrow();
      PoiType poiType = (PoiType)holder.value();
      PoiTypes.BEDS = Sets.newHashSet(PoiTypes.BEDS);
      PoiTypes.registerBlockStates(holder, blockStates);
      PoiTypes.BEDS.addAll(blockStates);
   }
}
