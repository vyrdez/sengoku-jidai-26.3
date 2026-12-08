package com.shioh.sengoku.block;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class TatamiBlock extends Block {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;

   public TatamiBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(AXIS, Axis.Y));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Axis axis = context.getClickedFace().getAxis();
      return (BlockState)this.defaultBlockState().setValue(AXIS, axis);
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
         case LEFT_RIGHT:
            if (axis == Axis.X) {
               return (BlockState)state.setValue(AXIS, Axis.X);
            } else {
               if (axis == Axis.Z) {
                  return (BlockState)state.setValue(AXIS, Axis.Z);
               }

               return state;
            }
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
