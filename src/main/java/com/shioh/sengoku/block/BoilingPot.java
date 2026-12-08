package com.shioh.sengoku.block;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.entity.BoilingPotEntity;
import com.shioh.sengoku.init.TansuBlockReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BoilingPot extends SmokerBlock {
   protected static final VoxelShape BASE_SHAPE = Shapes.box(0.1875, 0.1875, 0.1875, 0.8125, 0.5625, 0.8125);
   protected static final VoxelShape GROUNDED_SHAPE = Shapes.box(0.1875, 0.1875, 0.1875, 0.8125, 0.75, 0.8125);
   public static final BooleanProperty HANGING = BooleanProperty.create("hanging");

   public BoilingPot() {
      super(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, sengokuFabric.asId("boiling_pot")))
            .strength(3.5F)
            .sound(SoundType.STONE)
            .lightLevel(state -> state.getValue(LIT) ? 13 : 0)
            .noOcclusion()
      );
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(HANGING, false));
   }

   protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
      if (level.getBlockEntity(pos) instanceof BoilingPotEntity pot) {
         try {
            pot.dropAllContents(level, pos);
         } catch (Throwable var9) {
         }
      }

      super.affectNeighborsAfterRemoval(state, level, pos, moved);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{HANGING});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Direction clickedFace = context.getClickedFace();
      Direction facing = context.getHorizontalDirection().getOpposite();
      boolean hanging;
      if (clickedFace == Direction.UP) {
         hanging = false;
      } else if (clickedFace == Direction.DOWN) {
         hanging = true;
      } else if (Block.canSupportCenter(world, pos.above(), Direction.DOWN)) {
         hanging = true;
      } else {
         hanging = false;
      }

      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(HANGING, hanging)).setValue(FACING, facing)).setValue(LIT, false);
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return state.getValue(HANGING) ? Block.canSupportCenter(world, pos.above(), Direction.DOWN) : Block.canSupportCenter(world, pos.below(), Direction.UP);
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, Orientation orientation, boolean notify) {
      if (!state.canSurvive(world, pos)) {
         world.destroyBlock(pos, true);
      }

      super.neighborChanged(state, world, pos, block, orientation, notify);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BoilingPotEntity(pos, state);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      } else if (level.getBlockEntity(pos) instanceof BoilingPotEntity boiling) {
         player.openMenu(boiling);
         player.awardStat(Stats.INTERACT_WITH_SMOKER);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.PASS;
      }
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      if (type != TansuBlockReg.BOILING_POT_BLOCK_ENTITY) {
         return null;
      } else {
         return world.isClientSide() ? null : (lvl, pos, st, be) -> BoilingPotEntity.serverTick(lvl, pos, st, (BoilingPotEntity)be);
      }
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
      if ((Boolean)state.getValue(LIT)) {
         double x = pos.getX() + 0.5 + (rand.nextDouble() - 0.5) * 0.2;
         double y = pos.getY() + 0.6 + rand.nextDouble() * 0.2;
         double z = pos.getZ() + 0.5 + (rand.nextDouble() - 0.5) * 0.2;
         level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.01, 0.0);
         level.addParticle(ParticleTypes.FLAME, x, y - 0.08, z, 0.0, 0.01, 0.0);
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return state.getValue(HANGING) ? BASE_SHAPE : GROUNDED_SHAPE;
   }

   public boolean isCollisionShapeFullBlock(BlockState state, BlockGetter world, BlockPos pos) {
      return false;
   }
}
