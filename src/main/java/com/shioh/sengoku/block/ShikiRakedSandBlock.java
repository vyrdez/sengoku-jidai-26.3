package com.shioh.sengoku.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ShikiRakedSandBlock extends AbstractShikiRakedBlock {
   public ShikiRakedSandBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected BlockState getBaseState() {
      return Blocks.SAND.defaultBlockState();
   }
}
