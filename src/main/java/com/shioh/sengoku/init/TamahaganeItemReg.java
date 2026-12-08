package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.item.RepairHintItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;

public final class TamahaganeItemReg {
   private static ResourceKey<Item> key(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static final Item RAW_TAMAHAGANE = new Item(new Properties().setId(key("raw_tamahagane")).rarity(Rarity.UNCOMMON));
   public static final Item TAMAHAGANE = new RepairHintItem(new Properties().setId(key("tamahagane_ingot")).rarity(Rarity.UNCOMMON), "item.sengoku.tamahagane_ingot.tooltip");
   public static final Item TAMAHAGANE_UPGRADE_TEMPLATE = new RepairHintItem(
      new Properties().setId(key("tamahagane_upgrade_smithing_template")),
      "item.sengoku.tamahagane_upgrade_smithing_template.applies_to",
      "item.sengoku.tamahagane_upgrade_smithing_template.ingredients",
      "upgrade.sengoku.tamahagane_upgrade"
   );

   private TamahaganeItemReg() {
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("raw_tamahagane"), RAW_TAMAHAGANE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tamahagane_ingot"), TAMAHAGANE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tamahagane_upgrade_smithing_template"), TAMAHAGANE_UPGRADE_TEMPLATE);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
         entries.insertAfter(Items.RAW_IRON, new ItemLike[]{RAW_TAMAHAGANE});
         entries.insertAfter(Items.IRON_INGOT, new ItemLike[]{TAMAHAGANE});
         entries.insertAfter(TAMAHAGANE, new ItemLike[]{TAMAHAGANE_UPGRADE_TEMPLATE});
      });
      sengokuFabric.LOGGER.info("Registered raw_tamahagane and tamahagane_ingot items");
   }
}
