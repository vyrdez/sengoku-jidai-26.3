package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.IronSandBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public final class IronSandReg {
   public static final Block IRON_SAND = new IronSandBlock(
      Properties.of()
         .setId(ResourceKey.create(Registries.BLOCK, sengokuFabric.asId("iron_sand")))
         .mapColor(MapColor.COLOR_GRAY)
         .strength(3.0F)
         .sound(SoundType.SAND)
         .requiresCorrectToolForDrops()
         .noLootTable()
   );
   public static final Item IRON_SAND_ITEM = new BlockItem(
      IRON_SAND,
      new net.minecraft.world.item.Item.Properties()
         .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("iron_sand")))
         .useBlockDescriptionPrefix()
   );

   private IronSandReg() {
   }

   public static void registerBlocks() {
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("iron_sand"), IRON_SAND);
      sengokuFabric.LOGGER.info("Registered iron sand block");
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("iron_sand"), IRON_SAND_ITEM);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
         .register(entries -> entries.insertAfter(Items.GRAVEL, new ItemLike[]{IRON_SAND_ITEM}));
      sengokuFabric.LOGGER.info("Registered iron sand item");
   }
}
