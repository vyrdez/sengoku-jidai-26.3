package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.Tansu;
import com.shioh.sengoku.item.RiceItem;
import com.shioh.sengoku.item.TeaBottleItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;

public class TansuItemReg {
   private static ResourceKey<Item> key(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   private static Properties blockProps(String name) {
      return new Properties().setId(key(name)).useBlockDescriptionPrefix();
   }

   public static final BlockItem OAK_TANSU_I = new BlockItem(TansuBlockReg.OAK_TANSU, blockProps("oak_tansu_cabinet"));
   public static final BlockItem SPRUCE_TANSU_I = new BlockItem(TansuBlockReg.SPRUCE_TANSU, blockProps("black_pine_tansu_cabinet"));
   public static final BlockItem BIRCH_TANSU_I = new BlockItem(TansuBlockReg.BIRCH_TANSU, blockProps("birch_tansu_cabinet"));
   public static final BlockItem JUNGLE_TANSU_I = new BlockItem(TansuBlockReg.JUNGLE_TANSU, blockProps("kiso_tansu_cabinet"));
   public static final BlockItem ACACIA_TANSU_I = new BlockItem(TansuBlockReg.ACACIA_TANSU, blockProps("keyaki_tansu_cabinet"));
   public static final BlockItem DARK_OAK_TANSU_I = new BlockItem(TansuBlockReg.DARK_OAK_TANSU, blockProps("dark_cedar_tansu_cabinet"));
   public static final BlockItem MANGROVE_TANSU_I = new BlockItem(TansuBlockReg.MANGROVE_TANSU, blockProps("mangrove_tansu_cabinet"));
   public static final BlockItem CHERRY_TANSU_I = new BlockItem(TansuBlockReg.CHERRY_TANSU, blockProps("sakura_tansu_cabinet"));
   public static final BlockItem BAMBOO_TANSU_I = new BlockItem(TansuBlockReg.BAMBOO_TANSU, blockProps("bamboo_tansu_cabinet"));
   public static final BlockItem CRIMSON_TANSU_I = new BlockItem(TansuBlockReg.CRIMSON_TANSU, blockProps("bloodgood_tansu_cabinet").fireResistant());
   public static final BlockItem WARPED_TANSU_I = new BlockItem(TansuBlockReg.WARPED_TANSU, blockProps("weeping_willow_tansu_cabinet").fireResistant());
   public static final BlockItem SAKE_BARREL_I = new BlockItem(TansuBlockReg.SAKE_BARREL, blockProps("sake_barrel"));
   public static final BlockItem FISHING_NET_I = new BlockItem(TansuBlockReg.FISHING_NET, blockProps("fishing_net"));
   public static final BlockItem BASKET_I = new BlockItem(TansuBlockReg.BASKET, blockProps("basket"));
   public static final BlockItem BOILING_POT_I = new BlockItem(TansuBlockReg.BOILING_POT, blockProps("boiling_pot"));
   public static final Item RICE_I = new RiceItem(TansuBlockReg.RICE_CROP, new Properties().setId(key("rice")));
   public static final Item RAMIE_I = new BlockItem(TansuBlockReg.RAMIE_CROP, new Properties().setId(key("ramie")));
   public static final Item RAMIE_FIBER = new Item(new Properties().setId(key("ramie_fiber")));
   public static final Item TEA_LEAF = new Item(new Properties().setId(key("tea_leaf")));
   public static final Item TEA_SEEDS = new ItemNameBlockItem(TansuBlockReg.TEA_CROP, new Properties().setId(key("tea_seeds")));
   public static final Item TEA_BOTTLE = new TeaBottleItem(new Properties().setId(key("tea_bottle")));

   public static void registerItems() {
      registerItem(OAK_TANSU_I, Items.BARREL);
      registerItem(SPRUCE_TANSU_I, OAK_TANSU_I);
      registerItem(BIRCH_TANSU_I, SPRUCE_TANSU_I);
      registerItem(JUNGLE_TANSU_I, BIRCH_TANSU_I);
      registerItem(ACACIA_TANSU_I, JUNGLE_TANSU_I);
      registerItem(DARK_OAK_TANSU_I, ACACIA_TANSU_I);
      registerItem(MANGROVE_TANSU_I, DARK_OAK_TANSU_I);
      registerItem(CHERRY_TANSU_I, MANGROVE_TANSU_I);
      registerItem(BAMBOO_TANSU_I, CHERRY_TANSU_I);
      registerItem(CRIMSON_TANSU_I, BAMBOO_TANSU_I);
      registerItem(WARPED_TANSU_I, CRIMSON_TANSU_I);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_barrel"), SAKE_BARREL_I);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
         .register(entries -> entries.insertAfter(WARPED_TANSU_I, new ItemLike[]{SAKE_BARREL_I}));
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fishing_net"), FISHING_NET_I);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("basket"), BASKET_I);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("boiling_pot"), BOILING_POT_I);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
         entries.insertAfter(SAKE_BARREL_I, new ItemLike[]{FISHING_NET_I});
         entries.insertAfter(FISHING_NET_I, new ItemLike[]{BASKET_I});
         entries.insertAfter(BASKET_I, new ItemLike[]{BOILING_POT_I});
      });
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("rice"), RICE_I);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("ramie"), RAMIE_I);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("ramie_fiber"), RAMIE_FIBER);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tea_leaf"), TEA_LEAF);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tea_seeds"), TEA_SEEDS);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tea_bottle"), TEA_BOTTLE);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertAfter(RICE_I, new ItemLike[]{TEA_LEAF}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertAfter(Items.POTATO, new ItemLike[]{RICE_I}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
         .register(entries -> entries.insertAfter(Items.BEETROOT_SEEDS, new ItemLike[]{TEA_SEEDS}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
         .register(entries -> entries.insertAfter(TEA_SEEDS, new ItemLike[]{RAMIE_I}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
         .register(entries -> entries.insertAfter(Items.BONE, new ItemLike[]{RAMIE_FIBER}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
         .register(entries -> entries.insertAfter(RAMIE_FIBER, new ItemLike[]{TEA_LEAF}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertAfter(RICE_I, new ItemLike[]{TEA_LEAF}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertAfter(Items.HONEY_BOTTLE, new ItemLike[]{TEA_BOTTLE}));
   }

   private static void registerItem(BlockItem item, Item afterItem) {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId(((Tansu)item.getBlock()).tansuWoodType + "_tansu_cabinet"), item);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
         .register(entries -> entries.insertAfter(afterItem, new ItemLike[]{item}));
   }
}
