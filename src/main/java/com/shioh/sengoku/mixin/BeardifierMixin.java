package com.shioh.sengoku.mixin;

import com.shioh.sengoku.worldgen.AdjustableBeardBox;
import com.shioh.sengoku.worldgen.AdjustableBeardSettings;
import com.shioh.sengoku.worldgen.TerrainAdaptationOverrideResolver;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.Beardifier.Rigid;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Beardifier.class)
public abstract class BeardifierMixin {
   @Unique
   private AdjustableBeardBox[] sengoku$localBeards;

   @Inject(method = "forStructuresInChunk", at = @At("HEAD"), cancellable = true, require = 0)
   private static void sengoku$allowPieceTerrainOverrides(StructureManager structureManager, ChunkPos chunkPos, CallbackInfoReturnable<Beardifier> cir) {
      int minBlockX = chunkPos.getMinBlockX();
      int minBlockZ = chunkPos.getMinBlockZ();
      ObjectList<Rigid> rigidPieces = new ObjectArrayList<>(10);
      ObjectList<JigsawJunction> junctions = new ObjectArrayList<>(32);
      ObjectList<AdjustableBeardBox> localBeards = null;

      for (StructureStart structureStart : structureManager.startsForStructure(chunkPos.x(), chunkPos.z(), structure -> true)) {
         TerrainAdjustment structureAdjustment = structureStart.getStructure().terrainAdaptation();

         for (StructurePiece piece : structureStart.getPieces()) {
            if (piece instanceof PoolElementStructurePiece poolPiece) {
               StructurePoolElement element = poolPiece.getElement();
               if (element instanceof AdjustableBeardSettings settings) {
                  int radius = Math.max(1, settings.getHorizontalBeardRadius());
                  if (piece.isCloseToChunk(chunkPos, Math.max(12, radius))) {
                     if (localBeards == null) {
                        localBeards = new ObjectArrayList<>(4);
                     }
                     localBeards.add(
                        new AdjustableBeardBox(poolPiece.getBoundingBox(), radius, settings.getBeardStrength(), settings.getCarveStrength())
                     );
                  }
               }

               if (piece.isCloseToChunk(chunkPos, 12)) {
                  TerrainAdjustment pieceAdjustment = TerrainAdaptationOverrideResolver.resolveOrDefault(element, structureAdjustment);
                  if (element.getProjection() == Projection.RIGID && pieceAdjustment != TerrainAdjustment.NONE) {
                     rigidPieces.add(new Rigid(poolPiece.getBoundingBox(), pieceAdjustment, poolPiece.getGroundLevelDelta()));
                  }

                  if (pieceAdjustment != TerrainAdjustment.NONE) {
                     for (JigsawJunction junction : poolPiece.getJunctions()) {
                        int sourceX = junction.getSourceX();
                        int sourceZ = junction.getSourceZ();
                        if (sourceX > minBlockX - 12 && sourceZ > minBlockZ - 12 && sourceX < minBlockX + 15 + 12 && sourceZ < minBlockZ + 15 + 12) {
                           junctions.add(junction);
                        }
                     }
                  }
               }
            } else if (piece.isCloseToChunk(chunkPos, 12) && structureAdjustment != TerrainAdjustment.NONE) {
               rigidPieces.add(new Rigid(piece.getBoundingBox(), structureAdjustment, 0));
            }
         }
      }

      boolean hasLocalBeards = localBeards != null && !localBeards.isEmpty();
      if (rigidPieces.isEmpty() && junctions.isEmpty() && !hasLocalBeards) {
         cir.setReturnValue(Beardifier.EMPTY);
         return;
      }

      int minX = Integer.MAX_VALUE;
      int minY = Integer.MAX_VALUE;
      int minZ = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int maxY = Integer.MIN_VALUE;
      int maxZ = Integer.MIN_VALUE;

      for (Rigid rigid : rigidPieces) {
         BoundingBox b = rigid.box();
         minX = Math.min(minX, b.minX() - 24);
         minY = Math.min(minY, b.minY() - 24);
         minZ = Math.min(minZ, b.minZ() - 24);
         maxX = Math.max(maxX, b.maxX() + 24);
         maxY = Math.max(maxY, b.maxY() + 24);
         maxZ = Math.max(maxZ, b.maxZ() + 24);
      }

      for (JigsawJunction j : junctions) {
         minX = Math.min(minX, j.getSourceX() - 24);
         minY = Math.min(minY, j.getSourceGroundY() - 24);
         minZ = Math.min(minZ, j.getSourceZ() - 24);
         maxX = Math.max(maxX, j.getSourceX() + 24);
         maxY = Math.max(maxY, j.getSourceGroundY() + 24);
         maxZ = Math.max(maxZ, j.getSourceZ() + 24);
      }

      if (hasLocalBeards) {
         for (AdjustableBeardBox beard : localBeards) {
            BoundingBox b = beard.box;
            int r = Math.max(24, beard.radius);
            minX = Math.min(minX, b.minX() - r);
            minY = Math.min(minY, b.minY() - 24);
            minZ = Math.min(minZ, b.minZ() - r);
            maxX = Math.max(maxX, b.maxX() + r);
            maxY = Math.max(maxY, b.maxY() + 24);
            maxZ = Math.max(maxZ, b.maxZ() + r);
         }
      }

      BoundingBox affectedBox = new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
      Beardifier result = new Beardifier(rigidPieces, junctions, affectedBox);
      if (hasLocalBeards) {
         ((BeardifierMixin)(Object)result).sengoku$localBeards = localBeards.toArray(new AdjustableBeardBox[0]);
      }
      cir.setReturnValue(result);
   }

   @Inject(method = "sampleValueUnchecked", at = @At("RETURN"), cancellable = true, require = 0)
   private void sengoku$addAdjustableBeardContribution(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
      AdjustableBeardBox[] local = this.sengoku$localBeards;
      if (local == null) {
         return;
      }
      double contribution = 0.0;
      for (AdjustableBeardBox beardBox : local) {
         contribution += beardBox.computeContribution(x, y, z);
      }
      if (contribution != 0.0) {
         cir.setReturnValue((float)(cir.getReturnValue() + contribution));
      }
   }
}
