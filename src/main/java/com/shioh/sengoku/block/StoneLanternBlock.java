package com.shioh.sengoku.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StoneLanternBlock extends Block {
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 14.0, 13.0);

   public StoneLanternBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(LIT, Boolean.FALSE)).setValue(WATERLOGGED, Boolean.FALSE)
      );
   }

   protected InteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return !stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)
         ? InteractionResult.TRY_WITH_EMPTY_HAND
         : this.light(stack, state, level, pos, player, hand);
   }

   private InteractionResult light(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }

      if (!(Boolean)state.getValue(LIT)) {
         level.setBlock(pos, (BlockState)state.setValue(LIT, Boolean.TRUE), 11);
         level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
         if (!level.isClientSide()) {
            if (stack.is(Items.FLINT_AND_STEEL)) {
               stack.hurtAndBreak(1, player, hand);
            } else {
               stack.shrink(1);
            }

            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }
   }

   protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
      if (!level.isClientSide() && projectile.isOnFire() && !(Boolean)state.getValue(LIT)) {
         BlockPos pos = hit.getBlockPos();
         level.setBlock(pos, (BlockState)state.setValue(LIT, Boolean.TRUE), 11);
         level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
      }
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(LIT) && !(Boolean)state.getValue(WATERLOGGED)) {
         double x = pos.getX() + 0.5;
         double y = pos.getY() + 0.7;
         double z = pos.getZ() + 0.5;
         double offsetX = (random.nextDouble() - 0.5) * 0.1;
         double offsetZ = (random.nextDouble() - 0.5) * 0.1;
         boolean isSoulVariant = level.getBlockState(pos).getBlock().toString().contains("soul_stone_lantern");
         if (isSoulVariant) {
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + offsetX, y, z + offsetZ, 0.0, 0.0, 0.0);
            if (random.nextDouble() < 0.25) {
               level.addParticle(ParticleTypes.SOUL, x + offsetX, y + 0.1, z + offsetZ, 0.0, 0.0, 0.0);
            }
         } else {
            level.addParticle(ParticleTypes.FLAME, x + offsetX, y, z + offsetZ, 0.0, 0.0, 0.0);
            if (random.nextDouble() < 0.25) {
               level.addParticle(ParticleTypes.SMOKE, x + offsetX, y + 0.1, z + offsetZ, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIT, WATERLOGGED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
      boolean waterlogged = fluid.is(Fluids.WATER);
      return (BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, waterlogged)).setValue(LIT, Boolean.FALSE);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return canSupportCenter(level, pos.below(), Direction.UP);
   }

   protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
      return facing == Direction.DOWN && !this.canSurvive(state, level, currentPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, level, tickAccess, currentPos, facing, facingPos, facingState, random);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return type == PathComputationType.LAND ? false : super.isPathfindable(state, type);
   }
}
