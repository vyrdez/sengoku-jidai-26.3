package com.shioh.sengoku.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;

public class TatamiMatBlock extends SlabBlock {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;

   public TatamiMatBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(AXIS, Axis.Y)).setValue(TYPE, SlabType.BOTTOM));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{AXIS});
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
      if (state.getValue(TYPE) == SlabType.DOUBLE) {
         return false;
      }

      if (ctx.getItemInHand().getItem() != this.asItem()) {
         return false;
      }

      Direction side = ctx.getClickedFace();
      double hitY = ctx.getClickLocation().y - ctx.getClickedPos().getY();
      SlabType slabType = (SlabType)state.getValue(TYPE);
      return slabType == SlabType.BOTTOM
         ? side == Direction.UP || side != Direction.DOWN && hitY > 0.5
         : side == Direction.DOWN || side != Direction.UP && hitY <= 0.5;
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockPos pos = ctx.getClickedPos();
      LevelAccessor world = ctx.getLevel();
      BlockState existingState = world.getBlockState(pos);
      if (existingState.is(this)) {
         SlabType existingType = (SlabType)existingState.getValue(TYPE);
         if (existingType == SlabType.DOUBLE) {
            return existingState;
         }

         Direction clickedFace = ctx.getClickedFace();
         double hitY = ctx.getClickLocation().y - pos.getY();
         boolean shouldMerge;
         if (existingType == SlabType.BOTTOM) {
            shouldMerge = clickedFace == Direction.UP || clickedFace != Direction.DOWN && hitY > 0.5;
         } else {
            shouldMerge = clickedFace == Direction.DOWN || clickedFace != Direction.UP && hitY <= 0.5;
         }

         return shouldMerge ? (BlockState)existingState.setValue(TYPE, SlabType.DOUBLE) : null;
      } else {
         Axis axis = ctx.getClickedFace().getAxis();
         SlabType type = ctx.getClickLocation().y - pos.getY() > 0.5 ? SlabType.TOP : SlabType.BOTTOM;
         return (BlockState)((BlockState)this.defaultBlockState().setValue(AXIS, axis)).setValue(TYPE, type);
      }
   }


   public BlockState rotate(BlockState state, Rotation rotation) {
      Axis axis = (Axis)state.getValue(AXIS);
      switch (rotation) {
         case CLOCKWISE_90:
         case COUNTERCLOCKWISE_90:
            if (axis == Axis.X) {
               return (BlockState)state.setValue(AXIS, Axis.Z);
            } else {
               if (axis == Axis.Z) {
                  return (BlockState)state.setValue(AXIS, Axis.X);
               }

               return state;
            }
         default:
            return state;
      }
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      Axis axis = (Axis)state.getValue(AXIS);
      switch (mirror) {
         case FRONT_BACK:
            if (axis == Axis.X) {
               return (BlockState)state.setValue(AXIS, Axis.Z);
            } else {
               if (axis == Axis.Z) {
                  return (BlockState)state.setValue(AXIS, Axis.X);
               }

               return state;
            }
         default:
            return state;
      }
   }
}
