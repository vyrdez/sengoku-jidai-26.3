package com.shioh.sengoku.item;

import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;

public class RiceItem extends ItemNameBlockItem {
   public RiceItem(Block cropBlock, Properties properties) {
      super(cropBlock, properties.food(new Builder().nutrition(1).saturationModifier(0.6F).build()));
   }
}
