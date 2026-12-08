package com.shioh.sengoku.worldgen;

import java.util.List;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone;

public interface MultiExclusionZoneHolder {
   void sengoku$addExclusionZone(ExclusionZone var1);

   List<ExclusionZone> sengoku$getAdditionalExclusionZones();
}
