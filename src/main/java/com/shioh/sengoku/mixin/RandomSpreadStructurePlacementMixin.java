package com.shioh.sengoku.mixin;

import com.shioh.sengoku.worldgen.MultiExclusionZoneHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement.ExclusionZone;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RandomSpreadStructurePlacement.class)
public abstract class RandomSpreadStructurePlacementMixin implements MultiExclusionZoneHolder {
   @Unique
   private final List<ExclusionZone> sengoku$additionalExclusionZones = new ArrayList<>();

   @Shadow
   protected abstract boolean isPlacementChunk(ChunkGeneratorStructureState var1, int var2, int var3);

   @Override
   public void sengoku$addExclusionZone(ExclusionZone zone) {
      this.sengoku$additionalExclusionZones.add(zone);
   }

   @Override
   public List<ExclusionZone> sengoku$getAdditionalExclusionZones() {
      return this.sengoku$additionalExclusionZones;
   }

   @Inject(method = "isPlacementChunk", at = @At("RETURN"), cancellable = true)
   private void checkAdditionalExclusionZones(ChunkGeneratorStructureState state, int x, int z, CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         for (ExclusionZone zone : this.sengoku$additionalExclusionZones) {
            Holder<StructureSet> otherSet = zone.otherSet();
            int chunkCount = zone.chunkCount();
            StructureSet structureSet = (StructureSet)otherSet.value();
            StructurePlacement otherPlacement = structureSet.placement();
            if (otherPlacement instanceof RandomSpreadStructurePlacement) {
               for (int dx = -chunkCount; dx <= chunkCount; dx++) {
                  for (int dz = -chunkCount; dz <= chunkCount; dz++) {
                     RandomSpreadStructurePlacementMixin otherMixin = (RandomSpreadStructurePlacementMixin)otherPlacement;
                     if (otherMixin.isPlacementChunk(state, x + dx, z + dz)) {
                        cir.setReturnValue(false);
                        return;
                     }
                  }
               }
            }
         }
      }
   }
}
