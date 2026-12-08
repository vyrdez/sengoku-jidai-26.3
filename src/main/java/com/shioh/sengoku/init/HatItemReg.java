package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.item.HatArmorItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public final class HatItemReg {
   public static Item STRAW_HAT;
   public static Item BLACK_STRAW_HAT;
   public static Item WHITE_STRAW_HAT;
   public static Item SANDO_HAT;
   public static Item BLACK_SANDO_HAT;
   public static Item WHITE_SANDO_HAT;
   public static Item TENGAI_HAT;
   public static Item STRAW_CAPE;
   public static Item BLACK_STRAW_CAPE;
   public static Item WHITE_STRAW_CAPE;

   private HatItemReg() {
   }

   public static void registerItems() {
      STRAW_HAT = HatArmorItem.createStrawHat();
      BLACK_STRAW_HAT = HatArmorItem.createBlackStrawHat();
      WHITE_STRAW_HAT = HatArmorItem.createWhiteStrawHat();
      SANDO_HAT = HatArmorItem.createSandoHat();
      BLACK_SANDO_HAT = HatArmorItem.createBlackSandoHat();
      WHITE_SANDO_HAT = HatArmorItem.createWhiteSandoHat();
      TENGAI_HAT = HatArmorItem.createTengaiHat();
      STRAW_CAPE = HatArmorItem.createStrawCape();
      BLACK_STRAW_CAPE = HatArmorItem.createBlackStrawCape();
      WHITE_STRAW_CAPE = HatArmorItem.createWhiteStrawCape();
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("straw_hat"), STRAW_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("black_straw_hat"), BLACK_STRAW_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("white_straw_hat"), WHITE_STRAW_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sando_hat"), SANDO_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("black_sando_hat"), BLACK_SANDO_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("white_sando_hat"), WHITE_SANDO_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("tengai_hat"), TENGAI_HAT);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("straw_cape"), STRAW_CAPE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("black_straw_cape"), BLACK_STRAW_CAPE);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("white_straw_cape"), WHITE_STRAW_CAPE);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
         entries.insertAfter(Items.TURTLE_HELMET, new ItemLike[]{STRAW_HAT});
         entries.insertAfter(STRAW_HAT, new ItemLike[]{BLACK_STRAW_HAT});
         entries.insertAfter(BLACK_STRAW_HAT, new ItemLike[]{WHITE_STRAW_HAT});
         entries.insertAfter(WHITE_STRAW_HAT, new ItemLike[]{SANDO_HAT});
         entries.insertAfter(SANDO_HAT, new ItemLike[]{BLACK_SANDO_HAT});
         entries.insertAfter(BLACK_SANDO_HAT, new ItemLike[]{WHITE_SANDO_HAT});
         entries.insertAfter(WHITE_SANDO_HAT, new ItemLike[]{TENGAI_HAT});
         entries.insertAfter(TENGAI_HAT, new ItemLike[]{STRAW_CAPE});
         entries.insertAfter(STRAW_CAPE, new ItemLike[]{BLACK_STRAW_CAPE});
         entries.insertAfter(BLACK_STRAW_CAPE, new ItemLike[]{WHITE_STRAW_CAPE});
      });
   }
}
