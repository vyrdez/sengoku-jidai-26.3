package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.GrassBedBlock;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;

public class GrassBedItemInit {
   public static final Properties bedProperties = new Properties().stacksTo(1);
   public static final Properties boundBambooBedProperties = new Properties().stacksTo(16);
   public static final BlockItem GRASS_BED_I = new BlockItem(
      GrassBedBlockReg.GRASS_BED,
      new Properties().setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("grass_bed"))).useBlockDescriptionPrefix().stacksTo(16)
   );
   public static final List<Item> more_bed_items = new ArrayList<>();

   public static void registerBedItems() {
      registerBedItem(GRASS_BED_I, Items.BED.white());
      more_bed_items.add(Items.BED.white());
   }

   private static void registerBedItem(BlockItem bedItem, Item bedAfter) {
      GrassBedBlock block = (GrassBedBlock)bedItem.getBlock();
      String id = block.bedWoodType + "_bed";
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId(id), bedItem);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> entries.accept(bedItem));
      more_bed_items.add(bedItem);
   }

   private static void registerOtherBedItem(BlockItem otherBed) {
      GrassBedBlock block = (GrassBedBlock)otherBed.getBlock();
      String id = block.bedWoodType + "_bed";
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId(id), otherBed);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS).register(entries -> entries.accept(otherBed));
      more_bed_items.add(otherBed);
   }
}
