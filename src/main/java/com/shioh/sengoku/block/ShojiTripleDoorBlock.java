package com.shioh.sengoku.block;

import com.shioh.sengoku.util.ShojiProperties;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ShojiTripleDoorBlock extends net.minecraft.world.level.block.TripleDoorBlock {
   private static final double SLIDE_BLOCK = 0.5;

   public ShojiTripleDoorBlock(BlockSetType setType, Properties properties) {
      super(setType, properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(ShojiProperties.HANDLE, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ShojiProperties.HANDLE});
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      BlockState actual = state;
      if (state.getValue(net.minecraft.world.level.block.TripleDoorBlock.HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = level.getBlockState(pos.below());
         if (lower.getBlock() instanceof ShojiTripleDoorBlock) {
            actual = lower;
         }
      }

      net.minecraft.world.level.block.TripleDoorBlock.Part part = (net.minecraft.world.level.block.TripleDoorBlock.Part)actual.getValue(
         net.minecraft.world.level.block.TripleDoorBlock.PART
      );
      Direction facing = (Direction)actual.getValue(net.minecraft.world.level.block.TripleDoorBlock.FACING);
      if (part != net.minecraft.world.level.block.TripleDoorBlock.Part.LEFT && part != net.minecraft.world.level.block.TripleDoorBlock.Part.RIGHT) {
         return this.buildDetailedShape(actual, level, pos, context);
      }

      return switch (facing) {
         case SOUTH -> SOUTH_AABB;
         case WEST -> WEST_AABB;
         case NORTH -> NORTH_AABB;
         default -> EAST_AABB;
      };
   }

   private VoxelShape buildDetailedShape(BlockState actual, BlockGetter level, BlockPos pos, CollisionContext context) {
      Direction facing = (Direction)actual.getValue(net.minecraft.world.level.block.TripleDoorBlock.FACING);
      net.minecraft.world.level.block.TripleDoorBlock.Part part = (net.minecraft.world.level.block.TripleDoorBlock.Part)actual.getValue(
         net.minecraft.world.level.block.TripleDoorBlock.PART
      );
      boolean open = (Boolean)actual.getValue(net.minecraft.world.level.block.TripleDoorBlock.OPEN);
      if (!open) {
         return switch (facing) {
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            case NORTH -> NORTH_AABB;
            default -> EAST_AABB;
         };
      } else {
         int DOOR_UNITS = 24;
         int BLOCK_UNITS = 16;
         int THICKNESS = 3;
         int SLIDE_UNITS = 8;
         int leftDoorStart;
         int leftDoorEnd;
         int rightDoorStart;
         int rightDoorEnd;
         if (facing != Direction.NORTH && facing != Direction.EAST) {
            leftDoorStart = 24;
            leftDoorEnd = 48;
            rightDoorStart = 0;
            rightDoorEnd = 24;
         } else {
            leftDoorStart = 0;
            leftDoorEnd = 24;
            rightDoorStart = 24;
            rightDoorEnd = 48;
         }

         boolean widthIsX = facing == Direction.NORTH || facing == Direction.SOUTH;
         List<int[]> slices = new ArrayList<>();
         int blockIndex;
         if (facing != Direction.NORTH && facing != Direction.EAST) {
            switch (part) {
               case LEFT:
                  blockIndex = 2;
                  break;
               case MIDDLE:
                  blockIndex = 1;
                  break;
               default:
                  blockIndex = 0;
            }
         } else {
            switch (part) {
               case LEFT:
                  blockIndex = 0;
                  break;
               case MIDDLE:
                  blockIndex = 1;
                  break;
               default:
                  blockIndex = 2;
            }
         }

         int blockGlobalStart = blockIndex * 16;
         int blockGlobalEnd = blockGlobalStart + 16;
         BiConsumer<Integer, Integer> addIntersection = (ds, de) -> {
            int s = Math.max(ds, blockGlobalStart);
            int e = Math.min(de, blockGlobalEnd);
            if (e > s) {
               slices.add(new int[]{s - blockGlobalStart, e - blockGlobalStart});
            }
         };
         if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.LEFT) {
            addIntersection.accept(leftDoorStart, leftDoorEnd);
         } else if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.RIGHT) {
            addIntersection.accept(rightDoorStart, rightDoorEnd);
         } else {
            int middleStart = blockGlobalStart;
            int middleEnd = blockGlobalEnd;
            int leftS = Math.max(leftDoorStart, middleStart);
            int leftE = Math.min(leftDoorEnd, middleEnd);
            if (leftE > leftS) {
               slices.add(new int[]{leftS - middleStart, leftE - middleStart});
            }

            int rightS = Math.max(rightDoorStart, middleStart);
            int rightE = Math.min(rightDoorEnd, middleEnd);
            if (rightE > rightS) {
               slices.add(new int[]{rightS - middleStart, rightE - middleStart});
            }
         }

         double y0 = 0.0;
         double y1 = 16.0;
         VoxelShape result = Shapes.empty();

         for (int[] seg : slices) {
            int localStart = seg[0];
            int localEnd = seg[1];
            int globalSegStart = blockGlobalStart + localStart;
            int globalSegEnd = blockGlobalStart + localEnd;
            int slideX = 0;
            int slideZ = 0;
            boolean isLeftSlice = globalSegStart < leftDoorEnd && globalSegEnd > leftDoorStart;
            boolean isRightSlice = globalSegStart < rightDoorEnd && globalSegEnd > rightDoorStart;
            if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.LEFT && open) {
               Direction leftDir = facing.getCounterClockWise();
               slideX += leftDir.getStepX() * 8;
               slideZ += leftDir.getStepZ() * 8;
            } else if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.RIGHT && open) {
               Direction rightDir = facing.getClockWise();
               slideX += rightDir.getStepX() * 8;
               slideZ += rightDir.getStepZ() * 8;
            } else if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.MIDDLE) {
               if (isLeftSlice && open) {
                  Direction leftDir = facing.getCounterClockWise();
                  slideX += leftDir.getStepX() * 8;
                  slideZ += leftDir.getStepZ() * 8;
               }

               if (isRightSlice && open) {
                  Direction rightDir = facing.getClockWise();
                  slideX += rightDir.getStepX() * 8;
                  slideZ += rightDir.getStepZ() * 8;
               }
            }

            if (widthIsX) {
               double minX = localStart + slideX;
               double maxX = localEnd + slideX;
               double minY = y0;
               double maxY = y1;
               double minZ = (facing == Direction.NORTH ? 13.0 : 0.0) + (!open || !isLeftSlice && !isRightSlice ? 0 : slideZ);
               double maxZ = (facing == Direction.NORTH ? 16.0 : 3.0) + (!open || !isLeftSlice && !isRightSlice ? 0 : slideZ);
               result = Shapes.or(result, Shapes.box(minX / 16.0, minY / 16.0, minZ / 16.0, maxX / 16.0, maxY / 16.0, maxZ / 16.0));
            } else {
               double minZ = localStart + slideZ;
               double maxZ = localEnd + slideZ;
               double minY = y0;
               double maxY = y1;
               double minX = (facing == Direction.WEST ? 13.0 : 0.0) + (!open || !isLeftSlice && !isRightSlice ? 0 : slideX);
               double maxX = (facing == Direction.WEST ? 16.0 : 3.0) + (!open || !isLeftSlice && !isRightSlice ? 0 : slideX);
               result = Shapes.or(result, Shapes.box(minX / 16.0, minY / 16.0, minZ / 16.0, maxX / 16.0, maxY / 16.0, maxZ / 16.0));
            }
         }

         return result;
      }
   }

   @Override
   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!this.type().canOpenByHand()) {
         return InteractionResult.PASS;
      }

      net.minecraft.world.level.block.TripleDoorBlock.Part part = (net.minecraft.world.level.block.TripleDoorBlock.Part)state.getValue(
         net.minecraft.world.level.block.TripleDoorBlock.PART
      );
      if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.LEFT) {
         boolean leftSide = true;
      } else if (part == net.minecraft.world.level.block.TripleDoorBlock.Part.RIGHT) {
         boolean leftSide = false;
      } else {
         Vec3 loc = hit.getLocation();
         Direction facing = (Direction)state.getValue(net.minecraft.world.level.block.TripleDoorBlock.FACING);
         double rel;
         if (facing.getAxis() == Axis.X) {
            rel = loc.z - pos.getZ();
         } else {
            rel = loc.x - pos.getX();
         }

         Direction leftDir = facing.getCounterClockWise();
         boolean leftIsNegative = leftDir == Direction.WEST || leftDir == Direction.NORTH;
         if (leftIsNegative) {
            boolean leftSide = rel < 0.5;
         } else {
            boolean leftSide = rel > 0.5;
         }
      }

      BlockPos lower = state.getValue(net.minecraft.world.level.block.TripleDoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
      BlockState lowerState = level.getBlockState(lower);
      boolean currentlyOpen = (Boolean)lowerState.getValue(net.minecraft.world.level.block.TripleDoorBlock.OPEN);
      this.setOpenAll(player, level, pos, state, !currentlyOpen);
      return InteractionResult.SUCCESS;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      BlockState actual = state;
      if (state.getValue(net.minecraft.world.level.block.TripleDoorBlock.HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = level.getBlockState(pos.below());
         if (lower.getBlock() instanceof ShojiTripleDoorBlock) {
            actual = lower;
         }
      }

      return actual.getValue(net.minecraft.world.level.block.TripleDoorBlock.OPEN) ? Shapes.empty() : this.buildDetailedShape(actual, level, pos, context);
   }

   @Override
   public void setOpen(@Nullable Entity entity, Level level, BlockState state, BlockPos pos, boolean open, boolean leftSide) {
      this.setOpenAll(entity, level, pos, state, open);
   }

   public void setOpen(@Nullable Entity entity, Level level, BlockState state, BlockPos pos, boolean open) {
      this.setOpenAll(entity, level, pos, state, open);
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      switch (type) {
         case LAND:
         case AIR:
            return (Boolean)state.getValue(net.minecraft.world.level.block.TripleDoorBlock.OPEN);
         case WATER:
         default:
            return false;
      }
   }
}
