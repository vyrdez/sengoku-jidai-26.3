package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DoubleDoorBlock extends Block {
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
   public static final BooleanProperty SIDE = BooleanProperty.create("side");
   protected static final float AABB_DOOR_THICKNESS = 3.0F;
   protected static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
   protected static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape WEST_AABB = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
   private final BlockSetType type;

   public DoubleDoorBlock(BlockSetType type, Properties properties) {
      super(properties.sound(type.soundType()));
      this.type = type;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any())
                           .setValue(FACING, Direction.NORTH))
                        .setValue(OPEN, false))
                     .setValue(HINGE, DoorHingeSide.LEFT))
                  .setValue(POWERED, false))
               .setValue(HALF, DoubleBlockHalf.LOWER))
            .setValue(SIDE, false)
      );
   }

   public BlockSetType type() {
      return this.type;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Direction direction = (Direction)state.getValue(FACING);
      boolean bl = !(Boolean)state.getValue(OPEN);
      boolean bl2 = state.getValue(HINGE) == DoorHingeSide.RIGHT;

      return switch (direction) {
         case SOUTH -> bl ? SOUTH_AABB : (bl2 ? EAST_AABB : WEST_AABB);
         case WEST -> bl ? WEST_AABB : (bl2 ? SOUTH_AABB : NORTH_AABB);
         case NORTH -> bl ? NORTH_AABB : (bl2 ? WEST_AABB : EAST_AABB);
         default -> bl ? EAST_AABB : (bl2 ? NORTH_AABB : SOUTH_AABB);
      };
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.isOpen(state) ? Shapes.empty() : this.getShape(state, level, pos, context);
   }

   protected boolean canBeReplaced(BlockState state, Fluid fluid) {
      return false;
   }

   protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
      DoubleBlockHalf doubleBlockHalf = (DoubleBlockHalf)state.getValue(HALF);
      if (direction.getAxis() == Axis.Y && doubleBlockHalf == DoubleBlockHalf.LOWER == (direction == Direction.UP)) {
         return neighborState.getBlock() instanceof DoubleDoorBlock && neighborState.getValue(HALF) != doubleBlockHalf
            ? (BlockState)neighborState.setValue(HALF, doubleBlockHalf)
            : Blocks.AIR.defaultBlockState();
      } else {
         return doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
      }
   }

   protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
      if (explosion.canTriggerBlocks() && state.getValue(HALF) == DoubleBlockHalf.LOWER && this.type.canOpenByWindCharge() && !(Boolean)state.getValue(POWERED)) {
         this.setOpen(null, level, state, pos, !this.isOpen(state));
      }

      super.onExplosionHit(state, level, pos, explosion, dropConsumer);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return switch (pathComputationType) {
         case LAND, AIR -> state.getValue(OPEN);
         case WATER -> false;
         default -> throw new MatchException(null, null);
      };
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockPos = context.getClickedPos();
      Level level = context.getLevel();
      Direction facing = context.getHorizontalDirection();
      DoorHingeSide hinge = this.getHinge(context);
      Direction otherSide = hinge == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
      BlockPos otherLowerPos = blockPos.relative(otherSide);
      BlockPos otherUpperPos = otherLowerPos.above();
      if (blockPos.getY() < level.getMaxY() - 1
         && level.getBlockState(blockPos.above()).canBeReplaced(context)
         && level.getBlockState(otherLowerPos).canBeReplaced(context)
         && level.getBlockState(otherUpperPos).canBeReplaced(context)) {
         Direction left = facing.getCounterClockWise();
         Direction right = facing.getClockWise();
         BlockPos leftPos = blockPos.relative(left);
         BlockPos rightPos = blockPos.relative(right);
         if (!(level.getBlockState(leftPos).getBlock() instanceof DoorBlock) && !(level.getBlockState(rightPos).getBlock() instanceof DoorBlock)) {
            boolean powered = level.hasNeighborSignal(blockPos) || level.hasNeighborSignal(blockPos.above());
            boolean side = false;
            return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing))
                           .setValue(HINGE, hinge))
                        .setValue(POWERED, powered))
                     .setValue(OPEN, powered))
                  .setValue(HALF, DoubleBlockHalf.LOWER))
               .setValue(SIDE, side);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      level.setBlock(pos.above(), (BlockState)state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
      BlockPos otherLower = this.computeOtherLower(pos, state);
      BlockPos otherUpper = otherLower.above();
      if (level.getBlockState(otherLower).canBeReplaced() && level.getBlockState(otherUpper).canBeReplaced()) {
         DoorHingeSide sameHinge = (DoorHingeSide)state.getValue(HINGE);
         BlockState otherLowerState = (BlockState)((BlockState)((BlockState)state.setValue(HALF, DoubleBlockHalf.LOWER))
               .setValue(SIDE, !(Boolean)state.getValue(SIDE)))
            .setValue(HINGE, sameHinge);
         BlockState otherUpperState = (BlockState)otherLowerState.setValue(HALF, DoubleBlockHalf.UPPER);
         level.setBlock(otherLower, otherLowerState, 3);
         level.setBlock(otherUpper, otherUpperState, 3);
      }
   }

   private BlockPos computeOtherLower(BlockPos lower, BlockState lowerState) {
      Direction facing = (Direction)lowerState.getValue(FACING);
      DoorHingeSide hinge = (DoorHingeSide)lowerState.getValue(HINGE);
      if (!(Boolean)lowerState.getValue(SIDE)) {
         Direction otherSide = hinge == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
         return lower.relative(otherSide);
      } else {
         Direction otherSide = hinge == DoorHingeSide.LEFT ? facing.getCounterClockWise() : facing.getClockWise();
         return lower.relative(otherSide);
      }
   }

   @Nullable
   private BlockPos findPairedLower(Level level, BlockPos lower, BlockState lowerState) {
      if (!(lowerState.getBlock() instanceof DoubleDoorBlock)) {
         return null;
      }

      BlockPos expected = this.computeOtherLower(lower, lowerState);
      BlockState s = level.getBlockState(expected);
      return s.getBlock() instanceof DoubleDoorBlock
            && s.getValue(HALF) == DoubleBlockHalf.LOWER
            && s.getValue(SIDE) != lowerState.getValue(SIDE)
            && s.getValue(HINGE) == lowerState.getValue(HINGE)
         ? expected
         : null;
   }

   private DoorHingeSide getHinge(BlockPlaceContext context) {
      BlockGetter blockGetter = context.getLevel();
      BlockPos blockPos = context.getClickedPos();
      Direction direction = context.getHorizontalDirection();
      BlockPos blockPos2 = blockPos.above();
      Direction direction2 = direction.getCounterClockWise();
      BlockPos blockPos3 = blockPos.relative(direction2);
      BlockState blockState = blockGetter.getBlockState(blockPos3);
      BlockPos blockPos4 = blockPos2.relative(direction2);
      BlockState blockState2 = blockGetter.getBlockState(blockPos4);
      Direction direction3 = direction.getClockWise();
      BlockPos blockPos5 = blockPos.relative(direction3);
      BlockState blockState3 = blockGetter.getBlockState(blockPos5);
      BlockPos blockPos6 = blockPos2.relative(direction3);
      BlockState blockState4 = blockGetter.getBlockState(blockPos6);
      int i = (blockState.isCollisionShapeFullBlock(blockGetter, blockPos3) ? -1 : 0)
         + (blockState2.isCollisionShapeFullBlock(blockGetter, blockPos4) ? -1 : 0)
         + (blockState3.isCollisionShapeFullBlock(blockGetter, blockPos5) ? 1 : 0)
         + (blockState4.isCollisionShapeFullBlock(blockGetter, blockPos6) ? 1 : 0);
      boolean bl = blockState.getBlock() instanceof DoubleDoorBlock && blockState.getValue(HALF) == DoubleBlockHalf.LOWER;
      boolean bl2 = blockState3.getBlock() instanceof DoubleDoorBlock && blockState3.getValue(HALF) == DoubleBlockHalf.LOWER;
      if ((!bl || bl2) && i <= 0) {
         if ((!bl2 || bl) && i >= 0) {
            int j = direction.getStepX();
            int k = direction.getStepZ();
            Vec3 vec3 = context.getClickLocation();
            double d = vec3.x - blockPos.getX();
            double e = vec3.z - blockPos.getZ();
            return j < 0 && e < 0.5 || j > 0 && e > 0.5 || k < 0 && d > 0.5 || k > 0 && d < 0.5 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT;
         } else {
            return DoorHingeSide.LEFT;
         }
      } else {
         return DoorHingeSide.RIGHT;
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (!this.type.canOpenByHand()) {
         return InteractionResult.PASS;
      }

      boolean open = !this.isOpen(state);
      this.setOpen(player, level, state, pos, open);
      return InteractionResult.SUCCESS;
   }

   public boolean isOpen(BlockState state) {
      return (Boolean)state.getValue(OPEN);
   }

   public void setOpen(@Nullable Entity entity, Level level, BlockState state, BlockPos pos, boolean open) {
      if (state.is(this) && (Boolean)state.getValue(OPEN) != open) {
         BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
         BlockState lowerState = level.getBlockState(lower);
         if (lowerState.getBlock() instanceof DoubleDoorBlock) {
            level.setBlock(lower, (BlockState)lowerState.setValue(OPEN, open), 10);
         }

         BlockPos upper = lower.above();
         BlockState upperState = level.getBlockState(upper);
         if (upperState.getBlock() instanceof DoubleDoorBlock) {
            level.setBlock(upper, (BlockState)upperState.setValue(OPEN, open), 10);
         }

         BlockState currentLowerState = level.getBlockState(lower);
         BlockPos otherLower = this.findPairedLower(level, lower, currentLowerState);
         if (otherLower != null) {
            BlockPos otherUpper = otherLower.above();
            BlockState otherLowerState = level.getBlockState(otherLower);
            if (otherLowerState.getBlock() instanceof DoubleDoorBlock) {
               DoorHingeSide sameHinge = (DoorHingeSide)currentLowerState.getValue(HINGE);
               BlockState newOtherLower = (BlockState)((BlockState)((BlockState)((BlockState)otherLowerState.setValue(HINGE, sameHinge))
                        .setValue(FACING, (Direction)currentLowerState.getValue(FACING)))
                     .setValue(SIDE, !(Boolean)currentLowerState.getValue(SIDE)))
                  .setValue(OPEN, open);
               level.setBlock(otherLower, newOtherLower, 10);
            }

            BlockState otherUpperState = level.getBlockState(otherUpper);
            if (otherUpperState.getBlock() instanceof DoubleDoorBlock) {
               DoorHingeSide sameHinge = (DoorHingeSide)currentLowerState.getValue(HINGE);
               BlockState newOtherUpper = (BlockState)((BlockState)((BlockState)((BlockState)otherUpperState.setValue(HINGE, sameHinge))
                        .setValue(FACING, (Direction)currentLowerState.getValue(FACING)))
                     .setValue(SIDE, !(Boolean)currentLowerState.getValue(SIDE)))
                  .setValue(OPEN, open);
               level.setBlock(otherUpper, newOtherUpper, 10);
            }
         }

         this.playSound(entity, level, lower, open);
         level.gameEvent(entity, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, lower);
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide()) {
         BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
         if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            level.setBlock(lower.above(), Blocks.AIR.defaultBlockState(), 35);
         } else {
            level.setBlock(lower, Blocks.AIR.defaultBlockState(), 35);
         }

         BlockPos otherLower = this.findPairedLower(level, lower, state);
         if (otherLower != null) {
            BlockPos otherUpper = otherLower.above();
            BlockState otherLowerState = level.getBlockState(otherLower);
            if (otherLowerState.getBlock() instanceof DoubleDoorBlock) {
               level.setBlock(otherUpper, Blocks.AIR.defaultBlockState(), 35);
               level.setBlock(otherLower, Blocks.AIR.defaultBlockState(), 35);
            }
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, Orientation orientation, boolean movedByPiston) {
      if (!level.isClientSide()) {
         BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
         BlockState lowerState = level.getBlockState(lower);
         if (lowerState.getBlock() instanceof DoubleDoorBlock) {
            boolean thisSupport = this.isSupportIntact(level, lower);
            BlockPos otherLower = this.findPairedLower(level, lower, lowerState);
            boolean otherSupport = otherLower == null || this.isSupportIntact(level, otherLower);
            if (!thisSupport || !otherSupport) {
               this.breakWholeDoor(level, lower, otherLower);
               return;
            }
         }
      }

      boolean bl = level.hasNeighborSignal(pos)
         || level.hasNeighborSignal(pos.relative(state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN));
      if (!this.defaultBlockState().is(neighborBlock) && bl != (Boolean)state.getValue(POWERED)) {
         BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
         if (bl != (Boolean)state.getValue(OPEN)) {
            this.playSound(null, level, lower, bl);
            level.gameEvent(null, bl ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, lower);
         }

         BlockState lowerState = level.getBlockState(lower);
         if (lowerState.getBlock() instanceof DoubleDoorBlock) {
            level.setBlock(lower, (BlockState)((BlockState)lowerState.setValue(POWERED, bl)).setValue(OPEN, bl), 2);
         }

         BlockPos upper = lower.above();
         BlockState upperState = level.getBlockState(upper);
         if (upperState.getBlock() instanceof DoubleDoorBlock) {
            level.setBlock(upper, (BlockState)((BlockState)upperState.setValue(POWERED, bl)).setValue(OPEN, bl), 2);
         }

         BlockPos otherLower = this.findPairedLower(level, lower, lowerState);
         if (otherLower != null) {
            BlockPos otherUpper = otherLower.above();
            BlockState otherLowerState = level.getBlockState(otherLower);
            if (otherLowerState.getBlock() instanceof DoubleDoorBlock) {
               level.setBlock(otherLower, (BlockState)((BlockState)otherLowerState.setValue(POWERED, bl)).setValue(OPEN, bl), 2);
            }

            BlockState otherUpperState = level.getBlockState(otherUpper);
            if (otherUpperState.getBlock() instanceof DoubleDoorBlock) {
               level.setBlock(otherUpper, (BlockState)((BlockState)otherUpperState.setValue(POWERED, bl)).setValue(OPEN, bl), 2);
            }
         }
      }
   }

   private boolean isSupportIntact(LevelReader level, BlockPos lower) {
      BlockPos below = lower.below();
      BlockState belowState = level.getBlockState(below);
      return belowState.isFaceSturdy(level, below, Direction.UP);
   }

   private void breakWholeDoor(Level level, BlockPos lower, @Nullable BlockPos otherLower) {
      BlockPos dropLower = lower;
      BlockState lowerState = level.getBlockState(lower);
      if (lowerState.getBlock() instanceof DoubleDoorBlock) {
         boolean thisIsPlacedSide = !(Boolean)lowerState.getValue(SIDE);
         if (!thisIsPlacedSide && otherLower != null) {
            BlockState otherState = level.getBlockState(otherLower);
            if (otherState.getBlock() instanceof DoubleDoorBlock && !(Boolean)otherState.getValue(SIDE)) {
               dropLower = otherLower;
            }
         }
      }

      BlockPos[] toClear;
      if (otherLower != null) {
         toClear = new BlockPos[]{lower, lower.above(), otherLower, otherLower.above()};
      } else {
         toClear = new BlockPos[]{lower, lower.above()};
      }

      if (level.getBlockState(dropLower).getBlock() instanceof DoubleDoorBlock) {
         level.destroyBlock(dropLower, true);
      }

      for (BlockPos p : toClear) {
         if (!p.equals(dropLower)) {
            BlockState bs = level.getBlockState(p);
            if (bs.getBlock() instanceof DoubleDoorBlock) {
               level.setBlock(p, Blocks.AIR.defaultBlockState(), 35);
            }
         }
      }
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
      BlockState lowerColumnState = state.getValue(HALF) == DoubleBlockHalf.LOWER ? state : level.getBlockState(lower);
      if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
         BlockPos below = lower.below();
         BlockState belowState = level.getBlockState(below);
         return belowState.isFaceSturdy(level, below, Direction.UP);
      } else {
         return lowerColumnState.getBlock() instanceof DoubleDoorBlock && lowerColumnState.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }

   private void playSound(@Nullable Entity source, Level level, BlockPos pos, boolean isOpening) {
      level.playSound(
         source, pos, isOpening ? this.type.doorOpen() : this.type.doorClose(), SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F
      );
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      if (mirror == Mirror.NONE) {
         return state;
      }

      BlockState rotated = (BlockState)state.rotate(mirror.getRotation((Direction)state.getValue(FACING))).cycle(HINGE);
      return (BlockState)rotated.setValue(SIDE, !(Boolean)rotated.getValue(SIDE));
   }

   protected long getSeed(BlockState state, BlockPos pos) {
      return Mth.getSeed(pos.getX(), pos.below(state.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1).getY(), pos.getZ());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{HALF, FACING, OPEN, HINGE, POWERED, SIDE});
   }

   public static boolean isWoodenDoor(Level level, BlockPos pos) {
      return isWoodenDoor(level.getBlockState(pos));
   }

   public static boolean isWoodenDoor(BlockState state) {
      if (state.getBlock() instanceof DoubleDoorBlock) {
         DoubleDoorBlock doorBlock = (DoubleDoorBlock)state.getBlock();
         return doorBlock.type().canOpenByHand();
      } else {
         return false;
      }
   }
}
