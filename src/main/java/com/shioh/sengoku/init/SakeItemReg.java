package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.item.FermentedSakeItem;
import com.shioh.sengoku.item.SakeBottleItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;

public final class SakeItemReg {
   private static ResourceKey<Item> key(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static final Item FERMENTED_SAKE_BOTTLE = new FermentedSakeItem(new Properties().setId(key("fermented_sake_bottle")));
   public static final Item FERMENTED_SAKE_HEALING = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_healing")));
   public static final Item FERMENTED_SAKE_REGEN = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_regen")));
   public static final Item FERMENTED_SAKE_SWIFTNESS = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_swiftness")));
   public static final Item FERMENTED_SAKE_LEAPING = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_leaping")));
   public static final Item FERMENTED_SAKE_FIRE_RESIST = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_fire_resist")));
   public static final Item FERMENTED_SAKE_INVISIBILITY = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_invisibility")));
   public static final Item FERMENTED_SAKE_SLOW_FALLING = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_slow_falling")));
   public static final Item FERMENTED_SAKE_ABSORPTION = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_absorption")));
   public static final Item FERMENTED_SAKE_WATER_BREATHING = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_water_breathing")));
   public static final Item FERMENTED_SAKE_LUCK = new FermentedSakeItem(new Properties().setId(key("fermented_sake_of_luck")));
   public static final Item SAKE_BOTTLE = new SakeBottleItem(new Properties().setId(key("sake_bottle")));
   public static final Item SAKE_HEALING = new SakeBottleItem(new Properties().setId(key("sake_of_healing")));
   public static final Item SAKE_REGEN = new SakeBottleItem(new Properties().setId(key("sake_of_regen")));
   public static final Item SAKE_SWIFTNESS = new SakeBottleItem(new Properties().setId(key("sake_of_swiftness")));
   public static final Item SAKE_LEAPING = new SakeBottleItem(new Properties().setId(key("sake_of_leaping")));
   public static final Item SAKE_FIRE_RESIST = new SakeBottleItem(new Properties().setId(key("sake_of_fire_resist")));
   public static final Item SAKE_INVISIBILITY = new SakeBottleItem(new Properties().setId(key("sake_of_invisibility")));
   public static final Item SAKE_SLOW_FALLING = new SakeBottleItem(new Properties().setId(key("sake_of_slow_falling")));
   public static final Item SAKE_ABSORPTION = new SakeBottleItem(new Properties().setId(key("sake_of_absorption")));
   public static final Item SAKE_WATER_BREATHING = new SakeBottleItem(new Properties().setId(key("sake_of_water_breathing")));
   public static final Item SAKE_LUCK = new SakeBottleItem(new Properties().setId(key("sake_of_luck")));

   private SakeItemReg() {
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_bottle"), FERMENTED_SAKE_BOTTLE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_healing"), FERMENTED_SAKE_HEALING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_regen"), FERMENTED_SAKE_REGEN);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_swiftness"), FERMENTED_SAKE_SWIFTNESS);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_leaping"), FERMENTED_SAKE_LEAPING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_fire_resist"), FERMENTED_SAKE_FIRE_RESIST);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_invisibility"), FERMENTED_SAKE_INVISIBILITY);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_slow_falling"), FERMENTED_SAKE_SLOW_FALLING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_absorption"), FERMENTED_SAKE_ABSORPTION);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_water_breathing"), FERMENTED_SAKE_WATER_BREATHING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("fermented_sake_of_luck"), FERMENTED_SAKE_LUCK);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_BOTTLE}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_HEALING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_REGEN}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_SWIFTNESS}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_LEAPING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_FIRE_RESIST}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_INVISIBILITY}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_SLOW_FALLING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_ABSORPTION}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_WATER_BREATHING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(Items.POTION, new ItemLike[]{FERMENTED_SAKE_LUCK}));
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_bottle"), SAKE_BOTTLE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_healing"), SAKE_HEALING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_regen"), SAKE_REGEN);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_swiftness"), SAKE_SWIFTNESS);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_leaping"), SAKE_LEAPING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_fire_resist"), SAKE_FIRE_RESIST);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_invisibility"), SAKE_INVISIBILITY);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_slow_falling"), SAKE_SLOW_FALLING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_absorption"), SAKE_ABSORPTION);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_water_breathing"), SAKE_WATER_BREATHING);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_of_luck"), SAKE_LUCK);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(FERMENTED_SAKE_BOTTLE, new ItemLike[]{SAKE_BOTTLE}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_BOTTLE, new ItemLike[]{SAKE_HEALING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_HEALING, new ItemLike[]{SAKE_REGEN}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_REGEN, new ItemLike[]{SAKE_SWIFTNESS}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_SWIFTNESS, new ItemLike[]{SAKE_LEAPING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_LEAPING, new ItemLike[]{SAKE_FIRE_RESIST}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_FIRE_RESIST, new ItemLike[]{SAKE_INVISIBILITY}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_INVISIBILITY, new ItemLike[]{SAKE_SLOW_FALLING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_SLOW_FALLING, new ItemLike[]{SAKE_ABSORPTION}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_ABSORPTION, new ItemLike[]{SAKE_WATER_BREATHING}));
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
         .register(entries -> entries.insertBefore(SAKE_WATER_BREATHING, new ItemLike[]{SAKE_LUCK}));
   }
}
