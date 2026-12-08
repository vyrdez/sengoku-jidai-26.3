package com.shioh.sengoku.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class PaperLanternBlock extends LanternBlock {
   public PaperLanternBlock(Properties properties) {
      super(properties);
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      BlockState result = super.playerWillDestroy(level, pos, state, player);
      if (!level.isClientSide() && !player.isCreative()) {
         popResource(level, pos, new ItemStack(this.asItem()));
      }

      return result;
   }
}
