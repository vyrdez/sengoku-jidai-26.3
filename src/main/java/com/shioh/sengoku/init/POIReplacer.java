package com.shioh.sengoku.init;

import com.google.common.collect.UnmodifiableIterator;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.FishingNet;
import com.shioh.sengoku.mixin.PoiTypeAccessor;
import com.shioh.sengoku.mixin.PoiTypesAccessor;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.state.BlockState;

public class POIReplacer {
   public static void replaceFishermanPOI(FishingNet fishingNetBlock) {
      try {
         Holder<PoiType> fishermanHolder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOrThrow(PoiTypes.FISHERMAN);
         PoiType fishermanPoi = (PoiType)fishermanHolder.value();
         Map<BlockState, Holder<PoiType>> poiMap = PoiTypesAccessor.getPoiMap();
         Iterator<Entry<BlockState, Holder<PoiType>>> it = poiMap.entrySet().iterator();
         int removedFromMap = 0;

         while (it.hasNext()) {
            Entry<BlockState, Holder<PoiType>> entry = it.next();
            if (entry.getKey().getBlock() instanceof BarrelBlock && entry.getValue().equals(fishermanHolder)) {
               it.remove();
               removedFromMap++;
            }
         }

         int addedToMap = 0;
         UnmodifiableIterator matchingStates = fishingNetBlock.getStateDefinition().getPossibleStates().iterator();

         while (matchingStates.hasNext()) {
            BlockState state = (BlockState)matchingStates.next();
            if (!(Boolean)state.getValue(FishingNet.UPPER)) {
               poiMap.put(state, fishermanHolder);
               addedToMap++;
            }
         }

         sengokuFabric.LOGGER
            .info("POIReplacer: removed {} barrel states from TYPE_BY_STATE and added {} fishing net (lower-half only) states.", removedFromMap, addedToMap);
         Set<BlockState> matchingStatesx = fishermanPoi.matchingStates();
         Set<BlockState> desired = new HashSet<>(matchingStatesx);
         desired.removeIf(s -> s.getBlock() instanceof BarrelBlock);
         UnmodifiableIterator ex = fishingNetBlock.getStateDefinition().getPossibleStates().iterator();

         while (ex.hasNext()) {
            BlockState state = (BlockState)ex.next();
            if (!(Boolean)state.getValue(FishingNet.UPPER)) {
               desired.add(state);
            }
         }

         try {
            matchingStatesx.clear();
            matchingStatesx.addAll(desired);
            sengokuFabric.LOGGER.info("POIReplacer: updated fisherman PoiType.matchingStates in-place.");
         } catch (UnsupportedOperationException exx) {
            try {
               if (fishermanHolder instanceof Holder.Reference<PoiType> ref) {
                  ref.bindValue(new PoiType(Set.copyOf(desired), fishermanPoi.maxTickets(), fishermanPoi.validRange()));
                  sengokuFabric.LOGGER.info("POIReplacer: rebound fisherman PoiType holder with updated matchingStates.");
               } else {
                  Field f = PoiType.class.getDeclaredField("matchingStates");
                  f.setAccessible(true);
                  f.set(fishermanPoi, desired);
                  sengokuFabric.LOGGER.info("POIReplacer: replaced fisherman PoiType.matchingStates via reflection.");
               }
            } catch (Exception reflectEx) {
               sengokuFabric.LOGGER.error("POIReplacer: failed to replace matchingStates.", reflectEx);
            }
         }
      } catch (Exception ex) {
         sengokuFabric.LOGGER.error("POIReplacer: fatal error while replacing fisherman POI.", ex);
      }
   }
}
