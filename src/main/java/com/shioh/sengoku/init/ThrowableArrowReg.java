package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.item.ThrowableTippedArrow;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ItemLike;

public final class ThrowableArrowReg {
   private static ResourceKey<Item> key(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static final Item KUNAI = new ThrowableTippedArrow(new Properties().setId(key("kunai")).stacksTo(16));
   public static final Item POISON_KUNAI = new ThrowableTippedArrow(
      new Properties()
         .setId(key("poison_kunai"))
         .stacksTo(16)
         .component(
            DataComponents.POTION_CONTENTS,
            new PotionContents(Optional.empty(), Optional.of(5149489), List.of(new MobEffectInstance(MobEffects.POISON, 100, 0)), Optional.empty())
         )
   );
   public static final Item WEAKNESS_KUNAI = new ThrowableTippedArrow(
      new Properties()
         .setId(key("weakness_kunai"))
         .stacksTo(16)
         .component(
            DataComponents.POTION_CONTENTS,
            new PotionContents(Optional.empty(), Optional.of(4738376), List.of(new MobEffectInstance(MobEffects.WEAKNESS, 220, 0)), Optional.empty())
         )
   );
   public static final Item SLOWNESS_KUNAI = new ThrowableTippedArrow(
      new Properties()
         .setId(key("slowness_kunai"))
         .stacksTo(16)
         .component(
            DataComponents.POTION_CONTENTS,
            new PotionContents(Optional.empty(), Optional.of(5926017), List.of(new MobEffectInstance(MobEffects.SLOWNESS, 220, 0)), Optional.empty())
         )
   );

   private ThrowableArrowReg() {
   }

   public static void registerItems() {
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("kunai"), KUNAI);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("poison_kunai"), POISON_KUNAI);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("weakness_kunai"), WEAKNESS_KUNAI);
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("slowness_kunai"), SLOWNESS_KUNAI);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
         entries.insertAfter(Items.TIPPED_ARROW, new ItemLike[]{KUNAI});
         entries.insertAfter(KUNAI, new ItemLike[]{POISON_KUNAI});
         entries.insertAfter(POISON_KUNAI, new ItemLike[]{WEAKNESS_KUNAI});
         entries.insertAfter(WEAKNESS_KUNAI, new ItemLike[]{SLOWNESS_KUNAI});
      });
      sengokuFabric.LOGGER.info("Registered throwable kunai");
   }
}
