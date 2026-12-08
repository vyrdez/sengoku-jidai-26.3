package com.shioh.sengoku.material;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public class ConditionalToolMaterials {
   public static final Tier BRONZE = new Tier() {
      public int getUses() {
         return 350;
      }

      public float getSpeed() {
         return 7.0F;
      }

      public float getAttackDamageBonus() {
         return 2.5F;
      }

      public int getEnchantmentValue() {
         return 13;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ITEM).getOrThrow(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/bronze"))));
      }

      public TagKey<Block> getIncorrectBlocksForDrops() {
         return BlockTags.NEEDS_IRON_TOOL;
      }
   };
}
