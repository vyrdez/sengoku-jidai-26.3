package com.shioh.sengoku.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FishingNet extends Block {
   public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty UPPER = BooleanProperty.create("upper");
   private static final VoxelShape SHAPE_NORTH_SOUTH = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);
   private static final VoxelShape SHAPE_EAST_WEST = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);

   public FishingNet(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(UPPER, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, UPPER});
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      Direction dir = (Direction)state.getValue(FACING);
      return dir != Direction.NORTH && dir != Direction.SOUTH ? SHAPE_EAST_WEST : SHAPE_NORTH_SOUTH;
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getHorizontalDirection().getClockWise();
      BlockPos pos = ctx.getClickedPos();
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing)).setValue(UPPER, false);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moved) {
      if (!world.isClientSide() && !(Boolean)state.getValue(UPPER)) {
         BlockPos above = pos.above();
         if (world.getBlockState(above).isAir()) {
            world.setBlock(above, (BlockState)state.setValue(UPPER, true), 3);
         }
      }

      super.onPlace(state, world, pos, oldState, moved);
   }

   @Override
   protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel world, BlockPos pos, boolean moved) {
      if ((Boolean)state.getValue(UPPER)) {
         BlockPos below = pos.below();
         if (world.getBlockState(below).is(this)) {
            world.removeBlock(below, false);
         }
      } else {
         BlockPos above = pos.above();
         if (world.getBlockState(above).is(this)) {
            world.removeBlock(above, false);
         }
      }

      super.affectNeighborsAfterRemoval(state, world, pos, moved);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return type == PathComputationType.LAND ? false : super.isPathfindable(state, type);
   }
}
