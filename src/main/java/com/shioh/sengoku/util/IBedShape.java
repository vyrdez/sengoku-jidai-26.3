package com.shioh.sengoku.util;

import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface IBedShape {
   BooleanProperty mBedV$NORTH = BlockStateProperties.NORTH;
   BooleanProperty mBedV$EAST = BlockStateProperties.EAST;
   BooleanProperty mBedV$SOUTH = BlockStateProperties.SOUTH;
   BooleanProperty mBedV$WEST = BlockStateProperties.WEST;
   VoxelShape BASE = Block.box(0.0, 3.0, 0.0, 16.0, 9.0, 16.0);
   VoxelShape LEG_NORTH_WEST = Block.box(0.0, 0.0, 0.0, 3.0, 3.0, 3.0);
   VoxelShape LEG_SOUTH_WEST = Block.box(0.0, 0.0, 13.0, 3.0, 3.0, 16.0);
   VoxelShape LEG_NORTH_EAST = Block.box(13.0, 0.0, 0.0, 16.0, 3.0, 3.0);
   VoxelShape LEG_SOUTH_EAST = Block.box(13.0, 0.0, 13.0, 16.0, 3.0, 16.0);
   VoxelShape NORTH_SHAPE = Shapes.or(BASE, LEG_NORTH_WEST, LEG_NORTH_EAST);
   VoxelShape SOUTH_SHAPE = Shapes.or(BASE, LEG_SOUTH_WEST, LEG_SOUTH_EAST);
   VoxelShape WEST_SHAPE = Shapes.or(BASE, LEG_NORTH_WEST, LEG_SOUTH_WEST);
   VoxelShape EAST_SHAPE = Shapes.or(BASE, LEG_NORTH_EAST, LEG_SOUTH_EAST);
   VoxelShape FLAT_SHAPE_LEG_NW = Shapes.or(BASE, LEG_NORTH_WEST);
   VoxelShape FLAT_SHAPE_LEG_NE = Shapes.or(BASE, LEG_NORTH_EAST);
   VoxelShape FLAT_SHAPE_LEG_SW = Shapes.or(BASE, LEG_SOUTH_WEST);
   VoxelShape FLAT_SHAPE_LEG_SE = Shapes.or(BASE, LEG_SOUTH_EAST);
   double min = 0.0;
   double max = 16.0;
   double pb_h = 1.0;
   double pb_inset = 0.0;
   double pb_y1 = 9.0;
   double pb_y2 = 10.0;
   double pb_xz1 = 0.0;
   double pb_xz2 = 16.0;
   double pb_d = 8.0;
   VoxelShape PILLOW_BOTTOM_NORTH = Block.box(0.0, 9.0, 0.0, 16.0, 10.0, 8.0);
   VoxelShape PILLOW_BOTTOM_EAST = Block.box(8.0, 9.0, 0.0, 16.0, 10.0, 16.0);
   VoxelShape PILLOW_BOTTOM_SOUTH = Block.box(0.0, 9.0, 8.0, 16.0, 10.0, 16.0);
   VoxelShape PILLOW_BOTTOM_WEST = Block.box(0.0, 9.0, 0.0, 8.0, 10.0, 16.0);
   double pt_h = 1.0;
   double ptm_inset = 2.0;
   double pt_y1 = 10.0;
   double pt_y2 = 11.0;
   double ptm_xz1 = 2.0;
   double ptm_xz2 = 14.0;
   double ptm_xz_d = 7.0;
   VoxelShape PILLOW_TOP_MAIN_NORTH = Block.box(2.0, 10.0, 2.0, 14.0, 11.0, 7.0);
   VoxelShape PILLOW_TOP_MAIN_EAST = Block.box(9.0, 10.0, 2.0, 14.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_SOUTH = Block.box(2.0, 10.0, 9.0, 14.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_WEST = Block.box(2.0, 10.0, 2.0, 7.0, 11.0, 14.0);
   double pte_xz_d1 = 1.0;
   double pte_xz_d2 = 2.0;
   VoxelShape PILLOW_TOP_EDGE_NORTH = Block.box(3.0, 10.0, 1.0, 13.0, 11.0, 2.0);
   VoxelShape PILLOW_TOP_EDGE_EAST = Block.box(14.0, 10.0, 3.0, 15.0, 11.0, 13.0);
   VoxelShape PILLOW_TOP_EDGE_SOUTH = Block.box(3.0, 10.0, 14.0, 13.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_WEST = Block.box(1.0, 10.0, 3.0, 2.0, 11.0, 13.0);
   VoxelShape NORTH_SHAPE_PILLOWED = Shapes.or(NORTH_SHAPE, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH, PILLOW_TOP_EDGE_NORTH});
   VoxelShape EAST_SHAPE_PILLOWED = Shapes.or(EAST_SHAPE, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST, PILLOW_TOP_EDGE_EAST});
   VoxelShape SOUTH_SHAPE_PILLOWED = Shapes.or(SOUTH_SHAPE, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH, PILLOW_TOP_EDGE_SOUTH});
   VoxelShape WEST_SHAPE_PILLOWED = Shapes.or(WEST_SHAPE, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST, PILLOW_TOP_EDGE_WEST});
   VoxelShape PILLOW_TOP_MAIN_NORTH_E = Block.box(2.0, 10.0, 2.0, 16.0, 11.0, 7.0);
   VoxelShape PILLOW_TOP_MAIN_NORTH_W = Block.box(0.0, 10.0, 2.0, 14.0, 11.0, 7.0);
   VoxelShape PILLOW_TOP_MAIN_NORTH_EW = Block.box(0.0, 10.0, 2.0, 16.0, 11.0, 7.0);
   VoxelShape PILLOW_TOP_MAIN_EAST_N = Block.box(9.0, 10.0, 0.0, 14.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_EAST_S = Block.box(9.0, 10.0, 2.0, 14.0, 11.0, 16.0);
   VoxelShape PILLOW_TOP_MAIN_EAST_NS = Block.box(9.0, 10.0, 0.0, 14.0, 11.0, 16.0);
   VoxelShape PILLOW_TOP_MAIN_SOUTH_E = Block.box(2.0, 10.0, 9.0, 16.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_SOUTH_W = Block.box(0.0, 10.0, 9.0, 14.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_SOUTH_EW = Block.box(0.0, 10.0, 9.0, 16.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_WEST_N = Block.box(2.0, 10.0, 0.0, 7.0, 11.0, 14.0);
   VoxelShape PILLOW_TOP_MAIN_WEST_S = Block.box(2.0, 10.0, 2.0, 7.0, 11.0, 16.0);
   VoxelShape PILLOW_TOP_MAIN_WEST_NS = Block.box(2.0, 10.0, 0.0, 7.0, 11.0, 16.0);
   VoxelShape PILLOW_TOP_EDGE_NORTH_E = Block.box(3.0, 10.0, 1.0, 15.0, 11.0, 2.0);
   VoxelShape PILLOW_TOP_EDGE_NORTH_W = Block.box(1.0, 10.0, 1.0, 13.0, 11.0, 2.0);
   VoxelShape PILLOW_TOP_EDGE_NORTH_EW = Block.box(1.0, 10.0, 1.0, 15.0, 11.0, 2.0);
   VoxelShape PILLOW_TOP_EDGE_EAST_N = Block.box(14.0, 10.0, 1.0, 15.0, 11.0, 13.0);
   VoxelShape PILLOW_TOP_EDGE_EAST_S = Block.box(14.0, 10.0, 3.0, 15.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_EAST_NS = Block.box(14.0, 10.0, 1.0, 15.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_SOUTH_E = Block.box(3.0, 10.0, 14.0, 15.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_SOUTH_W = Block.box(1.0, 10.0, 14.0, 13.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_SOUTH_EW = Block.box(1.0, 10.0, 14.0, 15.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_WEST_N = Block.box(1.0, 10.0, 1.0, 2.0, 11.0, 13.0);
   VoxelShape PILLOW_TOP_EDGE_WEST_S = Block.box(1.0, 10.0, 3.0, 2.0, 11.0, 15.0);
   VoxelShape PILLOW_TOP_EDGE_WEST_NS = Block.box(1.0, 10.0, 1.0, 2.0, 11.0, 15.0);
   VoxelShape NORTH_SHAPE_PILLOWED_E = Shapes.or(FLAT_SHAPE_LEG_NW, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH_E, PILLOW_TOP_EDGE_NORTH_E});
   VoxelShape NORTH_SHAPE_PILLOWED_W = Shapes.or(FLAT_SHAPE_LEG_NE, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH_W, PILLOW_TOP_EDGE_NORTH_W});
   VoxelShape NORTH_SHAPE_PILLOWED_EW = Shapes.or(BASE, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH_EW, PILLOW_TOP_EDGE_NORTH_EW});
   VoxelShape EAST_SHAPE_PILLOWED_N = Shapes.or(FLAT_SHAPE_LEG_SE, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST_N, PILLOW_TOP_EDGE_EAST_N});
   VoxelShape EAST_SHAPE_PILLOWED_S = Shapes.or(FLAT_SHAPE_LEG_NE, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST_S, PILLOW_TOP_EDGE_EAST_S});
   VoxelShape EAST_SHAPE_PILLOWED_NS = Shapes.or(BASE, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST_NS, PILLOW_TOP_EDGE_EAST_NS});
   VoxelShape SOUTH_SHAPE_PILLOWED_E = Shapes.or(FLAT_SHAPE_LEG_SW, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH_E, PILLOW_TOP_EDGE_SOUTH_E});
   VoxelShape SOUTH_SHAPE_PILLOWED_W = Shapes.or(FLAT_SHAPE_LEG_SE, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH_W, PILLOW_TOP_EDGE_SOUTH_W});
   VoxelShape SOUTH_SHAPE_PILLOWED_EW = Shapes.or(BASE, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH_EW, PILLOW_TOP_EDGE_SOUTH_EW});
   VoxelShape WEST_SHAPE_PILLOWED_N = Shapes.or(FLAT_SHAPE_LEG_SW, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST_N, PILLOW_TOP_EDGE_WEST_N});
   VoxelShape WEST_SHAPE_PILLOWED_S = Shapes.or(FLAT_SHAPE_LEG_NW, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST_S, PILLOW_TOP_EDGE_WEST_S});
   VoxelShape WEST_SHAPE_PILLOWED_NS = Shapes.or(BASE, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST_NS, PILLOW_TOP_EDGE_WEST_NS});
   VoxelShape BB_BASE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   VoxelShape BB_BASE_1 = Block.box(0.0, 1.0, 0.0, 16.0, 9.0, 16.0);
   VoxelShape BB_NORTH_PILLOWED = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH, PILLOW_TOP_EDGE_NORTH})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_EAST_PILLOWED = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST, PILLOW_TOP_EDGE_EAST}).move(0.0, -0.0625, 0.0);
   VoxelShape BB_SOUTH_PILLOWED = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH, PILLOW_TOP_EDGE_SOUTH})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_WEST_PILLOWED = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST, PILLOW_TOP_EDGE_WEST}).move(0.0, -0.0625, 0.0);
   VoxelShape BB_NORTH_PILLOWED_E = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH_E, PILLOW_TOP_EDGE_NORTH_E})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_NORTH_PILLOWED_W = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH_W, PILLOW_TOP_EDGE_NORTH_W})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_NORTH_PILLOWED_EW = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_NORTH, PILLOW_TOP_MAIN_NORTH_EW, PILLOW_TOP_EDGE_NORTH_EW})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_EAST_PILLOWED_N = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST_N, PILLOW_TOP_EDGE_EAST_N})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_EAST_PILLOWED_S = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST_S, PILLOW_TOP_EDGE_EAST_S})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_EAST_PILLOWED_NS = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_EAST, PILLOW_TOP_MAIN_EAST_NS, PILLOW_TOP_EDGE_EAST_NS})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_SOUTH_PILLOWED_E = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH_E, PILLOW_TOP_EDGE_SOUTH_E})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_SOUTH_PILLOWED_W = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH_W, PILLOW_TOP_EDGE_SOUTH_W})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_SOUTH_PILLOWED_EW = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_SOUTH, PILLOW_TOP_MAIN_SOUTH_EW, PILLOW_TOP_EDGE_SOUTH_EW})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_WEST_PILLOWED_N = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST_N, PILLOW_TOP_EDGE_WEST_N})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_WEST_PILLOWED_S = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST_S, PILLOW_TOP_EDGE_WEST_S})
      .move(0.0, -0.0625, 0.0);
   VoxelShape BB_WEST_PILLOWED_NS = Shapes.or(BB_BASE_1, new VoxelShape[]{PILLOW_BOTTOM_WEST, PILLOW_TOP_MAIN_WEST_NS, PILLOW_TOP_EDGE_WEST_NS})
      .move(0.0, -0.0625, 0.0);
}
