package com.shioh.sengoku.block;

import com.shioh.sengoku.util.ShojiProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShojiDoorBlock extends DoorBlock {
   private static final double SLIDE = 13.0;
   public static final BooleanProperty HANDLE = ShojiProperties.HANDLE;

   public ShojiDoorBlock(BlockSetType setType, Properties properties) {
      super(setType, properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(HANDLE, false));
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      BlockState actualState = state;
      if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = level.getBlockState(pos.below());
         if (lower.getBlock() instanceof ShojiDoorBlock) {
            actualState = lower;
         }
      }

      Direction facing = (Direction)actualState.getValue(FACING);
      boolean open = (Boolean)actualState.getValue(OPEN);
      DoorHingeSide hinge = (DoorHingeSide)actualState.getValue(HINGE);
      if (!open) {
         switch (facing) {
            case NORTH:
               return box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
            case SOUTH:
               return box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0);
            case WEST:
               return box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0);
            case EAST:
            default:
               return box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0);
         }
      } else {
         switch (facing) {
            case NORTH:
               if (hinge == DoorHingeSide.LEFT) {
                  return box(-13.0, 0.0, 14.0, 3.0, 16.0, 16.0);
               }

               return box(13.0, 0.0, 14.0, 29.0, 16.0, 16.0);
            case SOUTH:
               if (hinge == DoorHingeSide.LEFT) {
                  return box(13.0, 0.0, 0.0, 29.0, 16.0, 2.0);
               }

               return box(-13.0, 0.0, 0.0, 3.0, 16.0, 2.0);
            case WEST:
               if (hinge == DoorHingeSide.LEFT) {
                  return box(14.0, 0.0, 13.0, 16.0, 16.0, 29.0);
               }

               return box(14.0, 0.0, -13.0, 16.0, 16.0, 3.0);
            case EAST:
            default:
               return hinge == DoorHingeSide.LEFT ? box(0.0, 0.0, -13.0, 2.0, 16.0, 3.0) : box(0.0, 0.0, 13.0, 2.0, 16.0, 29.0);
         }
      }
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      BlockState actualState = state;
      if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = level.getBlockState(pos.below());
         if (lower.getBlock() instanceof ShojiDoorBlock) {
            actualState = lower;
         }
      }

      return actualState.getValue(OPEN) ? Shapes.empty() : this.getShape(state, level, pos, context);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{HANDLE});
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
      super.onPlace(state, level, pos, oldState, moved);
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      switch (type) {
         case LAND:
         case AIR:
            return (Boolean)state.getValue(OPEN);
         case WATER:
         default:
            return false;
      }
   }
}
