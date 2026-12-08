package com.shioh.sengoku.block;

import com.shioh.sengoku.init.TansuItemReg;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class RamieCropBlock extends CropBlock {
   public RamieCropBlock(Properties properties) {
      super(properties);
   }

   protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
      return state.is(Blocks.FARMLAND);
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockState(pos.below()).is(Blocks.FARMLAND);
   }

   public void growCrops(ServerLevel world, BlockPos pos, BlockState state) {
      int newAge = Math.min(this.getAge(state) + 1, this.getMaxAge());
      BlockState newState = (BlockState)state.setValue(this.getAgeProperty(), newAge);
      world.setBlock(pos, newState, 3);
   }

   public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      BlockPos abovePos = pos.above();
      BlockState aboveState = world.getBlockState(abovePos);
      if (!aboveState.isAir()) {
         world.destroyBlock(pos, true);
      } else {
         if (this.getAge(state) < this.getMaxAge()) {
            float growthSpeed = getGrowthSpeed(this, world, pos);
            if (random.nextInt((int)(25.0F / growthSpeed) + 1) == 0) {
               this.growCrops(world, pos, state);
            }
         }
      }
   }

   public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
      return new ItemStack(TansuItemReg.RAMIE_I);
   }

   public Item asItem() {
      return TansuItemReg.RAMIE_I;
   }

   public Item getBaseSeedId() {
      return TansuItemReg.RAMIE_I;
   }
}
