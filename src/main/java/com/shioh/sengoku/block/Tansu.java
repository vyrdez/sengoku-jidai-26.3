package com.shioh.sengoku.block;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.entity.TansuEntity;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class Tansu extends BarrelBlock {
   public final String tansuWoodType;

   public Tansu(MapColor colour, String tansuWoodType) {
      super(Properties.ofFullCopy(Blocks.BARREL).setId(ResourceKey.create(Registries.BLOCK, sengokuFabric.asId(tansuWoodType + "_tansu_cabinet"))).mapColor(colour));
      this.tansuWoodType = tansuWoodType;
   }

   public Tansu(MapColor colour, SoundType soundType, String tansuWoodType) {
      super(Properties.ofFullCopy(Blocks.BARREL).setId(ResourceKey.create(Registries.BLOCK, sengokuFabric.asId(tansuWoodType + "_tansu_cabinet"))).mapColor(colour).sound(soundType));
      this.tansuWoodType = tansuWoodType;
   }

   @NotNull
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      if (level.getBlockEntity(pos) instanceof TansuEntity tansu) {
         player.openMenu(tansu);
         player.awardStat(Stats.OPEN_BARREL);
         if (level instanceof ServerLevel sl) { PiglinAi.angerNearbyPiglins(sl, player, true); }
      }

      return InteractionResult.CONSUME;
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof TansuEntity tansu) {
         tansu.recheckOpen();
      }
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TansuEntity(pos, state);
   }

   @NotNull
   public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
      Direction facing = context.getHorizontalDirection().getOpposite();
      return (BlockState)this.defaultBlockState().setValue(BlockStateProperties.FACING, facing);
   }

   @NotNull
   public BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
      return (BlockState)state.setValue(BlockStateProperties.FACING, rotation.rotate((Direction)state.getValue(BlockStateProperties.FACING)));
   }

   @NotNull
   public BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(BlockStateProperties.FACING)));
   }
}
