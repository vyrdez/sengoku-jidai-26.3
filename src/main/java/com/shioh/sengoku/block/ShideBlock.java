package com.shioh.sengoku.block;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShideBlock extends HorizontalDirectionalBlock {
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   private static final Map<Direction, VoxelShape> SHAPES = ImmutableMap.of(
      Direction.NORTH,
      Block.box(5.0, 3.0, 15.0, 11.0, 16.0, 16.0),
      Direction.SOUTH,
      Block.box(5.0, 3.0, 0.0, 11.0, 16.0, 1.0),
      Direction.WEST,
      Block.box(15.0, 3.0, 5.0, 16.0, 16.0, 11.0),
      Direction.EAST,
      Block.box(0.0, 3.0, 5.0, 1.0, 16.0, 11.0)
   );

   public ShideBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction direction = (Direction)state.getValue(FACING);
      BlockPos attachedPos = pos.relative(direction.getOpposite());
      BlockState attachedState = level.getBlockState(attachedPos);
      return attachedState.isFaceSturdy(level, attachedPos, direction) || !attachedState.isAir() && attachedState.isSolid();
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockState = this.defaultBlockState();
      LevelReader levelReader = context.getLevel();
      BlockPos blockPos = context.getClickedPos();
      Direction[] directions = context.getNearestLookingDirections();

      for (Direction direction : directions) {
         if (direction.getAxis().isHorizontal()) {
            Direction opposite = direction.getOpposite();
            blockState = (BlockState)blockState.setValue(FACING, opposite);
            if (blockState.canSurvive(levelReader, blockPos)) {
               return blockState;
            }
         }
      }

      return null;
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      return direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }
}
