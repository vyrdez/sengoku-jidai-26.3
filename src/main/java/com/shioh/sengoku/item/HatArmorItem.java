package com.shioh.sengoku.item;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.init.HatArmorMaterialReg;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class HatArmorItem extends ArmorItem {
   public HatArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
      super(material, type, properties);
   }

   private static ResourceKey<Item> key(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static Item createStrawHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.STRAW,
         Type.HELMET,
         new Properties()
            .setId(key("straw_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.BLOCK_BREAK_SPEED,
                     new AttributeModifier(sengokuFabric.asId("straw_hat_mining_speed"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createBlackStrawHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.STRAW_BLACK,
         Type.HELMET,
         new Properties()
            .setId(key("black_straw_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.BLOCK_BREAK_SPEED,
                     new AttributeModifier(sengokuFabric.asId("black_straw_hat_mining_speed"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createWhiteStrawHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.STRAW_WHITE,
         Type.HELMET,
         new Properties()
            .setId(key("white_straw_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.BLOCK_BREAK_SPEED,
                     new AttributeModifier(sengokuFabric.asId("white_straw_hat_mining_speed"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createSandoHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.SANDO,
         Type.HELMET,
         new Properties()
            .setId(key("sando_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.BLOCK_INTERACTION_RANGE,
                     new AttributeModifier(sengokuFabric.asId("sando_hat_block_range"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createBlackSandoHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.SANDO_BLACK,
         Type.HELMET,
         new Properties()
            .setId(key("black_sando_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.BLOCK_INTERACTION_RANGE,
                     new AttributeModifier(sengokuFabric.asId("black_sando_hat_block_range"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createWhiteSandoHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.SANDO_WHITE,
         Type.HELMET,
         new Properties()
            .setId(key("white_sando_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.BLOCK_INTERACTION_RANGE,
                     new AttributeModifier(sengokuFabric.asId("white_sando_hat_block_range"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createTengaiHat() {
      return new HatArmorItem(
         HatArmorMaterialReg.TENGAI,
         Type.HELMET,
         new Properties()
            .setId(key("tengai_hat"))
            .durability(Type.HELMET.getDurability(8))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.SNEAKING_SPEED,
                     new AttributeModifier(sengokuFabric.asId("tengai_hat_sneak_speed"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.HEAD
                  )
                  .build()
            )
      );
   }

   public static Item createStrawCape() {
      return new HatArmorItem(
         HatArmorMaterialReg.STRAW_CAPE,
         Type.CHESTPLATE,
         new Properties()
            .setId(key("straw_cape"))
            .durability(Type.CHESTPLATE.getDurability(16))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(Attributes.ARMOR, new AttributeModifier(sengokuFabric.asId("straw_cape_armor"), 1.0, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
                  .add(
                     Attributes.WATER_MOVEMENT_EFFICIENCY,
                     new AttributeModifier(sengokuFabric.asId("straw_cape_water_movement"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.CHEST
                  )
                  .build()
            )
      );
   }

   public static Item createBlackStrawCape() {
      return new HatArmorItem(
         HatArmorMaterialReg.STRAW_CAPE_BLACK,
         Type.CHESTPLATE,
         new Properties()
            .setId(key("black_straw_cape"))
            .durability(Type.CHESTPLATE.getDurability(16))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ARMOR, new AttributeModifier(sengokuFabric.asId("black_straw_cape_armor"), 1.0, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST
                  )
                  .add(
                     Attributes.WATER_MOVEMENT_EFFICIENCY,
                     new AttributeModifier(sengokuFabric.asId("black_straw_cape_water_movement"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.CHEST
                  )
                  .build()
            )
      );
   }

   public static Item createWhiteStrawCape() {
      return new HatArmorItem(
         HatArmorMaterialReg.STRAW_CAPE_WHITE,
         Type.CHESTPLATE,
         new Properties()
            .setId(key("white_straw_cape"))
            .durability(Type.CHESTPLATE.getDurability(16))
            .rarity(Rarity.COMMON)
            .component(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ARMOR, new AttributeModifier(sengokuFabric.asId("white_straw_cape_armor"), 1.0, Operation.ADD_VALUE), EquipmentSlotGroup.CHEST
                  )
                  .add(
                     Attributes.WATER_MOVEMENT_EFFICIENCY,
                     new AttributeModifier(sengokuFabric.asId("white_straw_cape_water_movement"), 1.0, Operation.ADD_VALUE),
                     EquipmentSlotGroup.CHEST
                  )
                  .build()
            )
      );
   }
}
