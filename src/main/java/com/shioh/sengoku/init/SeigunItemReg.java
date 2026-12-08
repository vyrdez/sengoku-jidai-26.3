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

public final class SeigunItemReg {
   private static ResourceKey<Item> key(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static final Item SEIGUN_UPGRADE_SMITHING_TEMPLATE = new RepairHintItem(
      new Properties().setId(key("seigun_upgrade_smithing_template")).rarity(Rarity.EPIC),
      "item.sengoku.seigun_upgrade_smithing_template.applies_to",
      "item.sengoku.seigun_upgrade_smithing_template.ingredients",
      "upgrade.sengoku.seigun_upgrade"
   );
   public static final Item RYOSHIN_UPGRADE_SMITHING_TEMPLATE = new RepairHintItem(
      new Properties().setId(key("ryoshin_upgrade_smithing_template")).rarity(Rarity.EPIC),
      "item.sengoku.ryoshin_upgrade_smithing_template.applies_to",
      "item.sengoku.ryoshin_upgrade_smithing_template.ingredients",
      "upgrade.sengoku.ryoshin_upgrade"
   );
   public static final Item BROKEN_ARMOR_PIECE = new RepairHintItem(new Properties().setId(key("broken_armor_piece")).rarity(Rarity.RARE), "item.sengoku.broken_armor_piece.tooltip");
   public static final Item BROKEN_HILT_PIECE = new RepairHintItem(new Properties().setId(key("broken_hilt_piece")).rarity(Rarity.RARE), "item.sengoku.broken_hilt_piece.tooltip");

   private SeigunItemReg() {
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("seigun_upgrade_smithing_template"), SEIGUN_UPGRADE_SMITHING_TEMPLATE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("ryoshin_upgrade_smithing_template"), RYOSHIN_UPGRADE_SMITHING_TEMPLATE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("broken_armor_piece"), BROKEN_ARMOR_PIECE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("broken_hilt_piece"), BROKEN_HILT_PIECE);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
         entries.insertAfter(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, new ItemLike[]{SEIGUN_UPGRADE_SMITHING_TEMPLATE});
         entries.insertAfter(SEIGUN_UPGRADE_SMITHING_TEMPLATE, new ItemLike[]{RYOSHIN_UPGRADE_SMITHING_TEMPLATE});
         entries.insertAfter(RYOSHIN_UPGRADE_SMITHING_TEMPLATE, new ItemLike[]{BROKEN_ARMOR_PIECE});
         entries.insertAfter(BROKEN_ARMOR_PIECE, new ItemLike[]{BROKEN_HILT_PIECE});
      });
      sengokuFabric.LOGGER.info("Registered Seigun ingredient items");
   }
}
