package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.ShikiRakedGravelBlock;
import com.shioh.sengoku.block.ShikiRakedSandBlock;
import com.shioh.sengoku.block.ShirakawaSunaBlock;
import com.shioh.sengoku.item.ZenGardenRakeItem;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public final class ZenGardenReg {
   private static ResourceKey<Block> blockKey(String name) {
      return ResourceKey.create(Registries.BLOCK, sengokuFabric.asId(name));
   }

   private static ResourceKey<Item> itemKey(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static final Block SHIKI_SAND = new ShikiRakedSandBlock(Properties.of().setId(blockKey("shiki_sand")).mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.SAND).noLootTable());
   public static final Block SHIKI_GRAVEL = new ShikiRakedGravelBlock(
      Properties.of().setId(blockKey("shiki_gravel")).mapColor(MapColor.STONE).strength(0.6F).sound(SoundType.GRAVEL).noLootTable()
   );
   public static final Block SHIRAKAWA_SUNA = new ShirakawaSunaBlock(Properties.ofFullCopy(Blocks.CONCRETE_POWDER.white()).setId(blockKey("shirakawa_suna")).noLootTable());
   public static final Item SHIKI_SAND_ITEM = new BlockItem(SHIKI_SAND, new net.minecraft.world.item.Item.Properties().setId(itemKey("shiki_sand")).useBlockDescriptionPrefix());
   public static final Item SHIKI_GRAVEL_ITEM = new BlockItem(SHIKI_GRAVEL, new net.minecraft.world.item.Item.Properties().setId(itemKey("shiki_gravel")).useBlockDescriptionPrefix());
   public static final Item SHIRAKAWA_SUNA_ITEM = new BlockItem(SHIRAKAWA_SUNA, new net.minecraft.world.item.Item.Properties().setId(itemKey("shirakawa_suna")).useBlockDescriptionPrefix());
   public static final Item ZEN_GARDEN_RAKE = new ZenGardenRakeItem(new net.minecraft.world.item.Item.Properties().setId(itemKey("zen_garden_rake")).durability(512));

   private ZenGardenReg() {
   }

   public static void registerBlocks() {
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("shiki_sand"), SHIKI_SAND);
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("shiki_gravel"), SHIKI_GRAVEL);
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("shirakawa_suna"), SHIRAKAWA_SUNA);
      sengokuFabric.LOGGER.info("Registered zen garden shiki blocks");
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shiki_sand"), SHIKI_SAND_ITEM);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shiki_gravel"), SHIKI_GRAVEL_ITEM);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shirakawa_suna"), SHIRAKAWA_SUNA_ITEM);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("zen_garden_rake"), ZEN_GARDEN_RAKE);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
         entries.insertAfter(Items.SUSPICIOUS_SAND, new ItemLike[]{SHIKI_SAND_ITEM});
         entries.insertAfter(Items.SUSPICIOUS_GRAVEL, new ItemLike[]{SHIKI_GRAVEL_ITEM});
         entries.insertAfter(SHIKI_SAND_ITEM, new ItemLike[]{SHIRAKAWA_SUNA_ITEM});
      });
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
         .register(entries -> entries.insertAfter(Items.BRUSH, new ItemLike[]{ZEN_GARDEN_RAKE}));
      sengokuFabric.LOGGER.info("Registered zen garden items");
   }
}
