package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TripleDoorBlock extends Block {
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty OPEN_LEFT = BooleanProperty.create("open_left");
   public static final EnumProperty<TripleDoorBlock.Part> PART = EnumProperty.create("part", TripleDoorBlock.Part.class);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   private final BlockSetType type;
   protected static final float AABB_DOOR_THICKNESS = 3.0F;
   protected static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
   protected static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape WEST_AABB = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
   protected static final VoxelShape FULL_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

   public TripleDoorBlock(BlockSetType type, Properties properties) {
      super(properties.sound(type.soundType()));
      this.type = type;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any())
                           .setValue(FACING, Direction.NORTH))
                        .setValue(HALF, DoubleBlockHalf.LOWER))
                     .setValue(PART, TripleDoorBlock.Part.MIDDLE))
                  .setValue(POWERED, false))
               .setValue(OPEN, false))
            .setValue(OPEN_LEFT, false)
      );
   }

   public BlockSetType type() {
      return this.type;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{HALF, FACING, PART, POWERED, OPEN, OPEN_LEFT});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos pos = context.getClickedPos();
      Level level = context.getLevel();
      Direction facing = context.getHorizontalDirection();
      Direction left = facing.getCounterClockWise();
      Direction right = facing.getClockWise();
      BlockPos leftLower = pos.relative(left);
      BlockPos rightLower = pos.relative(right);
      BlockPos above = pos.above();
      BlockPos leftUpper = leftLower.above();
      BlockPos rightUpper = rightLower.above();
      if (pos.getY() < level.getMaxY() - 1
         && level.getBlockState(above).canBeReplaced(context)
         && level.getBlockState(leftLower).canBeReplaced(context)
         && level.getBlockState(leftUpper).canBeReplaced(context)
         && level.getBlockState(rightLower).canBeReplaced(context)
         && level.getBlockState(rightUpper).canBeReplaced(context)) {
         boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(above);
         return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing)).setValue(HALF, DoubleBlockHalf.LOWER))
            .setValue(POWERED, powered);
      } else {
         return null;
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      level.setBlock(pos.above(), (BlockState)state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
      Direction facing = (Direction)state.getValue(FACING);
      Direction left = facing.getCounterClockWise();
      Direction right = facing.getClockWise();
      BlockPos leftLower = pos.relative(left);
      BlockPos leftUpper = leftLower.above();
      BlockPos rightLower = pos.relative(right);
      BlockPos rightUpper = rightLower.above();
      BlockState leftLowerState = (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing))
               .setValue(HALF, DoubleBlockHalf.LOWER))
            .setValue(PART, TripleDoorBlock.Part.LEFT))
         .setValue(POWERED, (Boolean)state.getValue(POWERED));
      BlockState leftUpperState = (BlockState)leftLowerState.setValue(HALF, DoubleBlockHalf.UPPER);
      BlockState rightLowerState = (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing))
               .setValue(HALF, DoubleBlockHalf.LOWER))
            .setValue(PART, TripleDoorBlock.Part.RIGHT))
         .setValue(POWERED, (Boolean)state.getValue(POWERED));
      BlockState rightUpperState = (BlockState)rightLowerState.setValue(HALF, DoubleBlockHalf.UPPER);
      if (level.getBlockState(leftLower).canBeReplaced() && level.getBlockState(leftUpper).canBeReplaced()) {
         level.setBlock(leftLower, leftLowerState, 3);
         level.setBlock(leftUpper, leftUpperState, 3);
      }

      if (level.getBlockState(rightLower).canBeReplaced() && level.getBlockState(rightUpper).canBeReplaced()) {
         level.setBlock(rightLower, rightLowerState, 3);
         level.setBlock(rightUpper, rightUpperState, 3);
      }
   }

   public void setOpenAll(@Nullable Entity entity, Level level, BlockPos pos, BlockState state, boolean open) {
      if (state.is(this)) {
         BlockPos middleLower = this.findMiddleLower(level, pos, state);
         if (middleLower != null) {
            Direction facing = (Direction)level.getBlockState(middleLower).getValue(FACING);
            BlockPos leftLower = middleLower.relative(facing.getCounterClockWise());
            BlockPos rightLower = middleLower.relative(facing.getClockWise());
            this.updatePart(level, middleLower, open);
            this.updatePart(level, middleLower.above(), open);
            this.updatePart(level, leftLower, open);
            this.updatePart(level, leftLower.above(), open);
            this.updatePart(level, rightLower, open);
            this.updatePart(level, rightLower.above(), open);
            this.playSound(entity, level, middleLower, open);
            level.gameEvent(entity, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, middleLower);
         }
      }
   }

   @Nullable
   private BlockPos findMiddleLower(Level level, BlockPos pos, BlockState state) {
      BlockPos candidate = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
      BlockState candidateState = level.getBlockState(candidate);
      if (candidateState.getBlock() instanceof TripleDoorBlock
         && candidateState.getValue(PART) == TripleDoorBlock.Part.MIDDLE
         && candidateState.getValue(HALF) == DoubleBlockHalf.LOWER) {
         return candidate;
      }

      for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
         BlockPos p = candidate.relative(d);
         BlockState bs = level.getBlockState(p);
         if (bs.getBlock() instanceof TripleDoorBlock && bs.getValue(PART) == TripleDoorBlock.Part.MIDDLE && bs.getValue(HALF) == DoubleBlockHalf.LOWER) {
            return p;
         }
      }

      return null;
   }

   private void updatePart(Level level, BlockPos pos, boolean open) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof TripleDoorBlock) {
         level.setBlock(pos, (BlockState)((BlockState)state.setValue(OPEN, open)).setValue(OPEN_LEFT, open), 10);
      }
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getCollisionShape(state, world, pos, context);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      BlockState actualForCollision = state;
      if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = world.getBlockState(pos.below());
         if (lower.getBlock() instanceof TripleDoorBlock) {
            actualForCollision = lower;
         }
      }

      if ((Boolean)actualForCollision.getValue(OPEN)) {
         return Shapes.empty();
      }

      BlockState actual = state;
      if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = world.getBlockState(pos.below());
         if (lower.getBlock() instanceof TripleDoorBlock) {
            actual = lower;
         }
      }

      Direction direction = (Direction)actual.getValue(FACING);
      boolean closed = !(Boolean)actual.getValue(OPEN);
      TripleDoorBlock.Part part = (TripleDoorBlock.Part)actual.getValue(PART);
      if (closed) {
         return switch (direction) {
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            case NORTH -> NORTH_AABB;
            default -> EAST_AABB;
         };
      } else {
         Direction leftDir = direction.getCounterClockWise();
         Direction rightDir = direction.getClockWise();

         Direction target = switch (part) {
            case LEFT -> leftDir;
            case RIGHT -> rightDir;
            default -> null;
         };
         if (part == TripleDoorBlock.Part.MIDDLE) {
            return Block.box(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
         }

         return switch (target) {
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            case NORTH -> NORTH_AABB;
            default -> EAST_AABB;
         };
      }
   }

   protected boolean canBeReplaced(BlockState state, Fluid fluid) {
      return false;
   }

   private void playSound(@Nullable Entity source, Level level, BlockPos pos, boolean isOpening) {
      level.playSound(
         source, pos, isOpening ? this.type.doorOpen() : this.type.doorClose(), SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F
      );
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!this.type.canOpenByHand()) {
         return InteractionResult.PASS;
      }

      BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
      BlockState lowerState = level.getBlockState(lower);
      boolean currentlyOpen = (Boolean)lowerState.getValue(OPEN);
      this.setOpenAll(player, level, pos, state, !currentlyOpen);
      return InteractionResult.SUCCESS;
   }

   public void setOpen(@Nullable Entity entity, Level level, BlockState state, BlockPos pos, boolean open, boolean leftSide) {
      this.setOpenAll(entity, level, pos, state, open);
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
      if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
         BlockPos below = lower.below();
         BlockState belowState = level.getBlockState(below);
         return belowState.isFaceSturdy(level, below, Direction.UP);
      } else {
         BlockState lowerState = state.getValue(HALF) == DoubleBlockHalf.LOWER ? state : level.getBlockState(lower);
         return lowerState.getBlock() instanceof TripleDoorBlock && lowerState.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return switch (type) {
         case LAND, AIR -> state.getValue(OPEN);
         case WATER -> false;
         default -> throw new MatchException(null, null);
      };
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean isMoving) {
      this.syncOpenState(level, pos, state);
      super.neighborChanged(state, level, pos, block, orientation, isMoving);
   }

   private void syncOpenState(Level level, BlockPos pos, BlockState state) {
      if (state.is(this)) {
         BlockPos middleLower = this.findMiddleLower(level, pos, state);
         if (middleLower != null) {
            Direction facing = (Direction)level.getBlockState(middleLower).getValue(FACING);
            BlockPos leftLower = middleLower.relative(facing.getCounterClockWise());
            BlockPos rightLower = middleLower.relative(facing.getClockWise());
            BlockState middleLowerState = level.getBlockState(middleLower);
            BlockState leftLowerState = level.getBlockState(leftLower);
            BlockState rightLowerState = level.getBlockState(rightLower);
            boolean anyOpen = middleLowerState.getBlock() instanceof TripleDoorBlock && (Boolean)middleLowerState.getValue(OPEN)
               || leftLowerState.getBlock() instanceof TripleDoorBlock && (Boolean)leftLowerState.getValue(OPEN)
               || rightLowerState.getBlock() instanceof TripleDoorBlock && (Boolean)rightLowerState.getValue(OPEN);
            BlockPos[] all = new BlockPos[]{leftLower, leftLower.above(), middleLower, middleLower.above(), rightLower, rightLower.above()};

            for (BlockPos p : all) {
               BlockState bs = level.getBlockState(p);
               if (bs.getBlock() instanceof TripleDoorBlock && ((Boolean)bs.getValue(OPEN) != anyOpen || (Boolean)bs.getValue(OPEN_LEFT) != anyOpen)) {
                  level.setBlock(p, (BlockState)((BlockState)bs.setValue(OPEN, anyOpen)).setValue(OPEN_LEFT, anyOpen), 10);
               }
            }
         }
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide()) {
         BlockPos middleLower = this.findMiddleLower(level, pos, state);
         if (middleLower == null) {
            return super.playerWillDestroy(level, pos, state, player);
         }

         Direction facing = (Direction)level.getBlockState(middleLower).getValue(FACING);
         BlockPos leftLower = middleLower.relative(facing.getCounterClockWise());
         BlockPos rightLower = middleLower.relative(facing.getClockWise());
         BlockPos[] all = new BlockPos[]{leftLower, leftLower.above(), middleLower, middleLower.above(), rightLower, rightLower.above()};

         for (BlockPos p : all) {
            if (!p.equals(pos)) {
               BlockState bs = level.getBlockState(p);
               if (bs.getBlock() instanceof TripleDoorBlock) {
                  level.destroyBlock(p, true);
               }
            }
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
      BlockPos middleLower = this.findMiddleLower(level, pos, state);
      if (middleLower != null) {
         Direction facing = (Direction)level.getBlockState(middleLower).getValue(FACING);
         BlockPos leftLower = middleLower.relative(facing.getCounterClockWise());
         BlockPos rightLower = middleLower.relative(facing.getClockWise());
         BlockPos[] all = new BlockPos[]{leftLower, leftLower.above(), middleLower, middleLower.above(), rightLower, rightLower.above()};

         for (BlockPos p : all) {
            BlockState bs = level.getBlockState(p);
            if (bs.getBlock() instanceof TripleDoorBlock) {
               level.setBlock(p, Blocks.AIR.defaultBlockState(), 35);
            }
         }
      }

      super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      if (mirror == Mirror.NONE) {
         return state;
      } else {
         BlockState rotated = state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
         TripleDoorBlock.Part part = (TripleDoorBlock.Part)rotated.getValue(PART);
         if (part == TripleDoorBlock.Part.LEFT) {
            return (BlockState)rotated.setValue(PART, TripleDoorBlock.Part.RIGHT);
         } else {
            return part == TripleDoorBlock.Part.RIGHT ? (BlockState)rotated.setValue(PART, TripleDoorBlock.Part.LEFT) : rotated;
         }
      }
   }

   public enum Part implements StringRepresentable {
      LEFT("left"),
      MIDDLE("middle"),
      RIGHT("right");

      private final String name;

      Part(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
