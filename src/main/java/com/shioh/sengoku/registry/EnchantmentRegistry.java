package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnchantmentRegistry {
   public static final ResourceKey<Enchantment> MIGHT = of("might");

   private static ResourceKey<Enchantment> of(String name) {
      return ResourceKey.create(Registries.ENCHANTMENT, Constants.ID(name));
   }

   public static void init() {
   }
}
