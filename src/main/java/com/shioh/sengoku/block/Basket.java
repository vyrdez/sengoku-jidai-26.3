package com.shioh.sengoku.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Basket extends Block {
   public static final IntegerProperty COUNT = IntegerProperty.create("count", 1, 4);

   public Basket(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(COUNT, 1));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{COUNT});
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      int count = (Integer)state.getValue(COUNT);
      double height = 8.0;
      if (count == 4) {
         height += 3.0;
      }

      double minX;
      double minZ;
      double maxX;
      double maxZ;
      if (count == 1) {
         minX = 4.5;
         minZ = 4.5;
         maxX = 11.5;
         maxZ = 11.5;
      } else {
         minX = 0.0;
         minZ = 0.0;
         maxX = 16.0;
         maxZ = 16.0;
      }

      return Block.box(minX, 0.0, minZ, maxX, height, maxZ);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return (Integer)state.getValue(COUNT) < 4;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState stateAtPos = world.getBlockState(pos);
      if (stateAtPos.getBlock() instanceof Basket) {
         int count = (Integer)stateAtPos.getValue(COUNT);
         return count < 4 ? (BlockState)stateAtPos.setValue(COUNT, count + 1) : stateAtPos;
      } else {
         return this.defaultBlockState();
      }
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      BlockState below = world.getBlockState(pos.below());
      return below.isFaceSturdy(world, pos.below(), Direction.UP);
   }
}
