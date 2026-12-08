package com.shioh.sengoku.registry;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents.Modify;

public class FabricLootTableModifier {
   public static void init() {
      LootTableEvents.MODIFY.register((Modify)(key, tableBuilder, source, registries) -> {
         if (source.isBuiltin()) {
            LootTableModifier.modifyLootTable(key.identifier(), tableBuilder);
         }
      });
   }
}
