package com.shioh.sengoku.registry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class LootTableModifier {
   private static final Map<ResourceKey<LootTable>, LootTableModifier.LootConfig> LOOT_TABLE_CONFIGS = new HashMap<>();

   public static void modifyLootTable(Identifier id, Builder tableBuilder) {
      ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, id);
      LootTableModifier.LootConfig config = LOOT_TABLE_CONFIGS.get(key);
      if (config != null) {
         addLootToTable(config, tableBuilder);
      }
   }

   private static void addLootToTable(LootTableModifier.LootConfig config, Builder tableBuilder) {
      if (config.enchanted()) {
         net.minecraft.world.level.storage.loot.LootPool.Builder enchantedPool = createBasePoolBuilder(config.items(), 1.0F)
            .apply(EnchantRandomlyFunction.randomEnchantment());
         if (config.applyDamage()) {
            applyDamage(enchantedPool);
         }

         net.minecraft.world.level.storage.loot.LootPool.Builder normalPool = createBasePoolBuilder(config.items(), 1.0F);
         tableBuilder.withPool(enchantedPool).withPool(normalPool);
      } else {
         net.minecraft.world.level.storage.loot.LootPool.Builder pool = createBasePoolBuilder(config.items(), 2.0F);
         if (config.applyDamage()) {
            applyDamage(pool);
         }

         tableBuilder.withPool(pool);
      }
   }

   private static net.minecraft.world.level.storage.loot.LootPool.Builder createBasePoolBuilder(List<Item> items, float maxRolls) {
      net.minecraft.world.level.storage.loot.LootPool.Builder builder = LootPool.lootPool().setRolls(ContextIntProviders.between(0, (int)maxRolls));

      for (Item item : items) {
         builder.add(LootItem.lootTableItem(item).setWeight(2));
      }

      return builder;
   }

   private static void applyDamage(net.minecraft.world.level.storage.loot.LootPool.Builder builder) {
      builder.apply(SetItemDamageFunction.setDamage(ContextFloatProviders.between(0.5F, 0.8F))).setBonusRolls(ContextFloatProviders.exactly(0.5F));
   }

   static {
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.JUNGLE_TEMPLE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), true, false));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.IGLOO_CHEST, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), true, false));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.SHIPWRECK_SUPPLY, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), true, false));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.SIMPLE_DUNGEON, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), false, false));
      LOOT_TABLE_CONFIGS.put(
         BuiltInLootTables.ABANDONED_MINESHAFT, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), false, false)
      );
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.DESERT_PYRAMID, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), false, false));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.PILLAGER_OUTPOST, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), false, false));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BURIED_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), true, false));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.SHIPWRECK_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), true, false));
      LOOT_TABLE_CONFIGS.put(
         BuiltInLootTables.STRONGHOLD_CORRIDOR, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), false, false)
      );
      LOOT_TABLE_CONFIGS.put(
         BuiltInLootTables.VILLAGE_WEAPONSMITH, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), false, false)
      );
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.RUINED_PORTAL, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BASTION_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.DIAMOND), true, true));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BASTION_OTHER, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true));
      LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BASTION_BRIDGE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true));
      LOOT_TABLE_CONFIGS.put(
         BuiltInLootTables.BASTION_HOGLIN_STABLE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true)
      );
      LOOT_TABLE_CONFIGS.put(
         BuiltInLootTables.END_CITY_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.DIAMOND), false, true)
      );
   }

   private record LootConfig(List<Item> items, boolean applyDamage, boolean enchanted) {
   }
}
