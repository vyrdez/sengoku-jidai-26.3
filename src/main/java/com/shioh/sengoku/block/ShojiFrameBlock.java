package com.shioh.sengoku.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ShojiFrameBlock extends StainedGlassPaneBlock {
   public ShojiFrameBlock(Properties settings) {
      super(DyeColor.WHITE, settings);
   }
}
