package com.shioh.sengoku.util.client;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.util.BedShapeState;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class ClientUtils {
   public static void checkActiveResourcePacks() {
      Collection<String> activePackList = Minecraft.getInstance().getResourcePackRepository().getSelectedIds();
      BedShapeState.isPillowedPackActive = activePackList.contains("sengoku:more-pillowed-bed-variants");
      BedShapeState.isPillowedConnectedPackActive = activePackList.contains("sengoku:more-pillowed-connected-bed-variants");
      BedShapeState.needsToBeChecked = false;
      if (BedShapeState.isPillowedPackActive && BedShapeState.isPillowedConnectedPackActive) {
         sengokuFabric.LOGGER.info("Found both regular and connected 'Pillowed' resource packs active. Attempting to disable redundant non-connected pack.");
         boolean success = Minecraft.getInstance().getResourcePackRepository().removePack("sengoku:more-pillowed-bed-variants");
         if (success) {
            sengokuFabric.LOGGER.info("Removed \"More 'Pillowed' Bed Variants\" from active resource packs.");
            activePackList.remove("more-pillowed-bed-variants");
         } else {
            sengokuFabric.LOGGER.warn("Failed to remove \"More 'Pillowed' Bed Variants\" from active resource packs.");
         }
      }
   }
}
