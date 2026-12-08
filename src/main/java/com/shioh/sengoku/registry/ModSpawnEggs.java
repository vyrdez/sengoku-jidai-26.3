package com.shioh.sengoku.registry;

import com.shioh.sengoku.sengokuFabric;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Item.Properties;

public class ModSpawnEggs {
   private static Item registerEgg(String name, EntityType<?> entityType) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("sengoku", name));
      return Registry.register(BuiltInRegistries.ITEM, key, new SpawnEggItem(new Properties().setId(key).spawnEgg(entityType)));
   }

   public static final Item BANDIT_SPAWN_EGG = registerEgg("bandit_spawn_egg", ModEntities.BANDIT);
   public static final Item RONIN_SPAWN_EGG = registerEgg("ronin_spawn_egg", ModEntities.RONIN);
   public static final Item WARLORD_SPAWN_EGG = registerEgg("warlord_spawn_egg", ModEntities.WARLORD);
   public static final Item SHINOBI_SPAWN_EGG = registerEgg("shinobi_spawn_egg", EntityTypes.ILLUSIONER);
   public static final Item SHINOBI_LORD_SPAWN_EGG = registerEgg("shinobi_lord_spawn_egg", ModEntities.SHINOBI_LORD);
   public static final Item YUKI_ONNA_SPAWN_EGG = registerEgg("yuki_onna_spawn_egg", ModEntities.YUKI_ONNA);
   public static final Item RED_CROWNED_CRANE_SPAWN_EGG = registerEgg("red_crowned_crane_spawn_egg", ModEntities.RED_CROWNED_CRANE);
   public static final Item ONIKUMA_SPAWN_EGG = registerEgg("onikuma_spawn_egg", ModEntities.ONIKUMA);
   public static final Item ONI_BRUTE_SPAWN_EGG = registerEgg("oni_brute_spawn_egg", ModEntities.ONI_BRUTE);
   public static final Item GAKI_SPAWN_EGG = registerEgg("gaki_spawn_egg", ModEntities.GAKI);
   public static final Item KOJIN_SPAWN_EGG = registerEgg("kojin_spawn_egg", ModEntities.KOJIN);
   public static final Item NINGYO_SPAWN_EGG = registerEgg("ningyo_spawn_egg", ModEntities.NINGYO);
   public static final Item KAMIIKE_HIME_SPAWN_EGG = registerEgg("kamiike_hime_spawn_egg", ModEntities.KAMIIKE_HIME);
   public static final Item AKUGYO_SPAWN_EGG = registerEgg("akugyo_spawn_egg", ModEntities.AKUGYO);
   public static final Item UMI_INU_SPAWN_EGG = registerEgg("umi_inu_spawn_egg", ModEntities.UMI_INU);
   public static final Item SARUGAMI_SPAWN_EGG = registerEgg("sarugami_spawn_egg", ModEntities.SARUGAMI);
   public static final Item MACAQUE_SPAWN_EGG = registerEgg("macaque_spawn_egg", ModEntities.MACAQUE);
   public static final Item CROW_SPAWN_EGG = registerEgg("crow_spawn_egg", ModEntities.CROW);
   public static final Item HITOTSUME_NYUDO_SPAWN_EGG = registerEgg("hitotsume_nyudo_spawn_egg", ModEntities.HITOTSUME_NYUDO);
   public static final Item GASHADOKU_SPAWN_EGG = registerEgg("gashadokuro_spawn_egg", EntityTypes.GIANT);
   public static final Item GORYO_SPAWN_EGG = registerEgg("goryo_spawn_egg", ModEntities.GORYO);
   public static final Item SHIRYO_SPAWN_EGG = registerEgg("shiryo_spawn_egg", ModEntities.SHIRYO);
   public static final Item UMI_NYOBO_SPAWN_EGG = registerEgg("umi_nyobo_spawn_egg", ModEntities.UMI_NYOBO);
   public static final Item MAIKUBI_SPAWN_EGG = registerEgg("maikubi_spawn_egg", ModEntities.MAIKUBI);
   public static final Item OMUKADE_SPAWN_EGG = registerEgg("omukade_spawn_egg", ModEntities.OMUKADE);
   public static final Item IKUCHI_SPAWN_EGG = registerEgg("ikuchi_spawn_egg", ModEntities.IKUCHI);
   public static final Item UMI_BOZU_SPAWN_EGG = registerEgg("umi_bozu_spawn_egg", ModEntities.UMI_BOZU);
   public static final Item KOBAYAKAWA_ASHIGARU_SPAWN_EGG = registerEgg("kobayakawa_ashigaru_spawn_egg", ModEntities.KOBAYAKAWA_ASHIGARU);
   public static final Item KOBAYAKAWA_SAMURAI_SPAWN_EGG = registerEgg("kobayakawa_samurai_spawn_egg", ModEntities.KOBAYAKAWA_SAMURAI);
   public static final Item KOBAYAKAWA_SOHEI_SPAWN_EGG = registerEgg("kobayakawa_sohei_spawn_egg", ModEntities.KOBAYAKAWA_SOHEI);
   public static final Item TAKEDA_ASHIGARU_SPAWN_EGG = registerEgg("takeda_ashigaru_spawn_egg", ModEntities.TAKEDA_ASHIGARU);
   public static final Item TAKEDA_SAMURAI_SPAWN_EGG = registerEgg("takeda_samurai_spawn_egg", ModEntities.TAKEDA_SAMURAI);
   public static final Item TAKEDA_SOHEI_SPAWN_EGG = registerEgg("takeda_sohei_spawn_egg", ModEntities.TAKEDA_SOHEI);
   public static final Item SATOMI_ASHIGARU_SPAWN_EGG = registerEgg("satomi_ashigaru_spawn_egg", ModEntities.SATOMI_ASHIGARU);
   public static final Item SATOMI_SAMURAI_SPAWN_EGG = registerEgg("satomi_samurai_spawn_egg", ModEntities.SATOMI_SAMURAI);
   public static final Item SATOMI_SOHEI_SPAWN_EGG = registerEgg("satomi_sohei_spawn_egg", ModEntities.SATOMI_SOHEI);

   public static void register() {
      sengokuFabric.LOGGER.info("Registered spawn eggs");
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(content -> {
         content.accept(BANDIT_SPAWN_EGG);
         content.accept(RONIN_SPAWN_EGG);
         content.accept(WARLORD_SPAWN_EGG);
         content.accept(SHINOBI_SPAWN_EGG);
         content.accept(SHINOBI_LORD_SPAWN_EGG);
         content.accept(YUKI_ONNA_SPAWN_EGG);
         content.accept(ONIKUMA_SPAWN_EGG);
         content.accept(ONI_BRUTE_SPAWN_EGG);
         content.accept(GAKI_SPAWN_EGG);
         content.accept(SARUGAMI_SPAWN_EGG);
         content.accept(GORYO_SPAWN_EGG);
         content.accept(SHIRYO_SPAWN_EGG);
         content.accept(UMI_NYOBO_SPAWN_EGG);
         content.accept(MACAQUE_SPAWN_EGG);
         content.accept(CROW_SPAWN_EGG);
         content.accept(HITOTSUME_NYUDO_SPAWN_EGG);
         content.accept(OMUKADE_SPAWN_EGG);
         content.accept(KOBAYAKAWA_ASHIGARU_SPAWN_EGG);
         content.accept(KOBAYAKAWA_SAMURAI_SPAWN_EGG);
         content.accept(KOBAYAKAWA_SOHEI_SPAWN_EGG);
         content.accept(TAKEDA_ASHIGARU_SPAWN_EGG);
         content.accept(TAKEDA_SAMURAI_SPAWN_EGG);
         content.accept(TAKEDA_SOHEI_SPAWN_EGG);
         content.accept(SATOMI_ASHIGARU_SPAWN_EGG);
         content.accept(SATOMI_SAMURAI_SPAWN_EGG);
         content.accept(SATOMI_SOHEI_SPAWN_EGG);

         try {
            content.accept(RED_CROWNED_CRANE_SPAWN_EGG);
         } catch (Throwable var2) {
         }
      });
   }
}
