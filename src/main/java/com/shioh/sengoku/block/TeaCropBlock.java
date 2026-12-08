package com.shioh.sengoku.block;

import com.shioh.sengoku.init.TansuItemReg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class TeaCropBlock extends CropBlock {
   public TeaCropBlock(Properties properties) {
      super(properties);
   }

   protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
      return state.is(Blocks.FARMLAND);
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockState(pos.below()).is(Blocks.FARMLAND);
   }

   public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
      return new ItemStack(TansuItemReg.TEA_LEAF);
   }

   public Item asItem() {
      return TansuItemReg.TEA_SEEDS;
   }

   public Item getBaseSeedId() {
      return TansuItemReg.TEA_SEEDS;
   }
}
