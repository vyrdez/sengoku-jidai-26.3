package com.shioh.sengoku.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class TerrainFillingProjection {
   private static final boolean ENABLE_TERRAIN_ADAPTATION = true;

   public static void fillTerrainBeforePlacement(
      LevelAccessor level, StructureTemplate template, StructurePlaceSettings settings, BlockPos pos, BoundingBox structureBox, BoundingBox chunkBox, RandomSource random
   ) {
      int minX = structureBox.minX();
      int maxX = structureBox.maxX();
      int minZ = structureBox.minZ();
      int maxZ = structureBox.maxZ();
      int passMinX = Math.max(minX, chunkBox.minX());
      int passMaxX = Math.min(maxX, chunkBox.maxX());
      int passMinZ = Math.max(minZ, chunkBox.minZ());
      int passMaxZ = Math.min(maxZ, chunkBox.maxZ());
      if (passMinX <= passMaxX && passMinZ <= passMaxZ) {
         int structureBaseY = structureBox.minY();
         int minFillY = Math.max(level.getMinY() + 1, structureBaseY - 16);
         boolean netherLike = level.dimensionType().hasCeiling();
         BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

         for (int x = passMinX; x <= passMaxX; x++) {
            for (int z = passMinZ; z <= passMaxZ; z++) {
               int groundY = findSolidBelow(level, mutable, x, structureBaseY - 1, z, minFillY);
               if (groundY < structureBaseY - 1) {
                  fillColumn(level, mutable, x, z, groundY + 1, structureBaseY, netherLike, random);
               }
            }
         }
      }
   }

   private static int findSolidBelow(LevelAccessor level, BlockPos.MutableBlockPos mutable, int x, int startY, int z, int minY) {
      for (int y = startY; y >= minY; y--) {
         mutable.set(x, y, z);
         BlockState st = level.getBlockState(mutable);
         if (!st.isAir() && !st.is(Blocks.CAVE_AIR) && !st.is(Blocks.VOID_AIR) && !st.liquid() && !st.canBeReplaced()) {
            return y;
         }
      }
      return minY - 1;
   }

   private static void fillColumn(
      LevelAccessor level, BlockPos.MutableBlockPos mutable, int x, int z, int startY, int targetY, boolean netherLike, RandomSource random
   ) {
      for (int y = startY; y < targetY; y++) {
         mutable.set(x, y, z);
         BlockState currentState = level.getBlockState(mutable);
         if (currentState.isAir() || currentState.is(Blocks.CAVE_AIR) || currentState.is(Blocks.VOID_AIR) || currentState.liquid() || currentState.canBeReplaced()) {
            BlockState fillBlock = netherLike ? getNetherFillBlock(y, targetY) : getFillBlock(level, mutable, y, targetY, random);
            level.setBlock(mutable, fillBlock, 2);
         }
      }
   }

   private static BlockState getNetherFillBlock(int currentY, int targetY) {
      int depth = targetY - currentY;
      return depth <= 2 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState();
   }

   private static void fillColumnTop(LevelAccessor level, BlockPos basePos, int startY, int targetY, RandomSource random) {
      BlockPos topPos = basePos.atY(targetY - 1);
      BlockState currentState = level.getBlockState(topPos);
      if (currentState.isAir() || currentState.is(Blocks.CAVE_AIR)) {
         BlockState belowState = level.getBlockState(basePos.atY(startY - 1));
         BlockState fillBlock;
         if (belowState.is(Blocks.GRASS_BLOCK) || belowState.is(Blocks.DIRT) || belowState.is(Blocks.PODZOL) || belowState.is(Blocks.MYCELIUM)) {
            fillBlock = Blocks.GRASS_BLOCK.defaultBlockState();
         } else if (belowState.is(Blocks.SAND) || belowState.is(Blocks.SANDSTONE)) {
            fillBlock = Blocks.SAND.defaultBlockState();
         } else if (belowState.is(Blocks.GRAVEL)) {
            fillBlock = Blocks.GRAVEL.defaultBlockState();
         } else {
            fillBlock = Blocks.DIRT.defaultBlockState();
         }

         level.setBlock(topPos, fillBlock, 2);
      }
   }

   private static BlockState getFillBlock(LevelAccessor level, BlockPos pos, int currentY, int targetY, RandomSource random) {
      int depthFromTarget = targetY - currentY;
      if (depthFromTarget > 3) {
         return Blocks.STONE.defaultBlockState();
      }
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
      boolean sandy = isSandyTerrain(level.getBlockState(neighbor.set(x, y, z - 1)))
         || isSandyTerrain(level.getBlockState(neighbor.set(x, y, z + 1)))
         || isSandyTerrain(level.getBlockState(neighbor.set(x + 1, y, z)))
         || isSandyTerrain(level.getBlockState(neighbor.set(x - 1, y, z)))
         || isSandyTerrain(level.getBlockState(neighbor.set(x, y - 1, z)));
      if (sandy) {
         return random.nextFloat() < 0.8F ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
      } else {
         return depthFromTarget == 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
      }
   }

   private static boolean isSandyTerrain(BlockState state) {
      return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE);
   }
}
