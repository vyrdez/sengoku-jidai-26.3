package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.item.RepairHintItem;
import com.shioh.sengoku.item.ShinobiArmorItem;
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

public final class ShinobiItemReg {
   public static final Item TATTERED_SHINOBI_CLOTH = new RepairHintItem(
      new Properties().setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("tattered_shinobi_cloth"))),
      "item.sengoku.tattered_shinobi_cloth.tooltip"
   );
   public static final Item TENGU_FEATHER = new RepairHintItem(
      new Properties().setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("tengu_feather"))).rarity(Rarity.EPIC),
      "item.sengoku.tengu_feather.tooltip"
   );
   public static final Item SHINOBI_HOOD = ShinobiArmorItem.createHelmet();
   public static final Item SHINOBI_SHOULDER_PLATES = ShinobiArmorItem.createChestplate();
   public static final Item SHINOBI_SASH = ShinobiArmorItem.createLeggings();
   public static final Item SHINOBI_THIGH_GUARDS = ShinobiArmorItem.createBoots();

   private ShinobiItemReg() {
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tattered_shinobi_cloth"), TATTERED_SHINOBI_CLOTH);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tengu_feather"), TENGU_FEATHER);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shinobi_hood"), SHINOBI_HOOD);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shinobi_shoulder_plates"), SHINOBI_SHOULDER_PLATES);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shinobi_sash"), SHINOBI_SASH);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("shinobi_thigh_guards"), SHINOBI_THIGH_GUARDS);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
         entries.insertAfter(Items.LEATHER, new ItemLike[]{TATTERED_SHINOBI_CLOTH});
         entries.insertAfter(Items.FEATHER, new ItemLike[]{TENGU_FEATHER});
      });
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
         entries.insertAfter(Items.CHAINMAIL_BOOTS, new ItemLike[]{SHINOBI_HOOD});
         entries.insertAfter(SHINOBI_HOOD, new ItemLike[]{SHINOBI_SHOULDER_PLATES});
         entries.insertAfter(SHINOBI_SHOULDER_PLATES, new ItemLike[]{SHINOBI_SASH});
         entries.insertAfter(SHINOBI_SASH, new ItemLike[]{SHINOBI_THIGH_GUARDS});
      });
   }
}
