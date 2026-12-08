package com.shioh.sengoku.block;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.entity.SakeBarrelEntity;
import com.shioh.sengoku.init.TansuBlockReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SakeBarrel extends BarrelBlock {
   public SakeBarrel(SoundType soundType) {
      super(Properties.ofFullCopy(Blocks.BARREL).setId(ResourceKey.create(Registries.BLOCK, sengokuFabric.asId("sake_barrel"))).sound(soundType));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(BlockStateProperties.FACING, Direction.NORTH))
            .setValue(BlockStateProperties.OPEN, false)
      );
   }

   public SakeBarrel(MapColor ignored, SoundType soundType) {
      this(soundType);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{BlockStateProperties.FACING, BlockStateProperties.OPEN});
   }

   @NotNull
   public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
      Direction facing = context.getHorizontalDirection().getOpposite();
      return (BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.FACING, facing)).setValue(BlockStateProperties.OPEN, false);
   }

   @NotNull
   public BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
      return (BlockState)state.setValue(BlockStateProperties.FACING, rotation.rotate((Direction)state.getValue(BlockStateProperties.FACING)));
   }

   @NotNull
   public BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(BlockStateProperties.FACING)));
   }

   @NotNull
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      if (level.getBlockEntity(pos) instanceof SakeBarrelEntity sake) {
         player.openMenu(sake);
         player.awardStat(Stats.OPEN_BARREL);
         if (level instanceof ServerLevel sl) { PiglinAi.angerNearbyPiglins(sl, player, true); }
      }

      return InteractionResult.CONSUME;
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof SakeBarrelEntity sake) {
         sake.recheckOpen();
      }
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SakeBarrelEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide() ? null : createTickerHelper(type, TansuBlockReg.SAKE_BARREL_BLOCK_ENTITY, SakeBarrelEntity::tick);
   }
}
