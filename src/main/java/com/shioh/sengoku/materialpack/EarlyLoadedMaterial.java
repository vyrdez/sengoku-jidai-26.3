package com.shioh.sengoku.materialpack;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class EarlyLoadedMaterial {
   private final String material_name;
   private final int durability;
   private final float attack_damage_bonus;
   private final float attack_speed_bonus;
   private final float reach_bonus;
   private final int enchantability;
   private final String repair_ingredient;

   public EarlyLoadedMaterial(
      String material_name,
      int durability,
      float attack_damage_bonus,
      float attack_speed_bonus,
      float reach_bonus,
      int enchantability,
      String repair_ingredient
   ) {
      this.material_name = material_name;
      this.durability = durability;
      this.attack_damage_bonus = attack_damage_bonus;
      this.attack_speed_bonus = attack_speed_bonus;
      this.reach_bonus = reach_bonus;
      this.enchantability = enchantability;
      this.repair_ingredient = repair_ingredient;
   }

   private Ingredient createRepairIngredient(String repair_ingredient) {
      if (repair_ingredient.startsWith("#")) {
         Identifier identifier = Identifier.bySeparator(repair_ingredient.substring(1), ':');
         return Ingredient.of(BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ITEM).getOrThrow(TagKey.create(Registries.ITEM, identifier)));
      } else {
         Identifier identifier = Identifier.bySeparator(repair_ingredient, ':');
         return Ingredient.of(new ItemLike[]{() -> (Item)BuiltInRegistries.ITEM.getValue(identifier)});
      }
   }

   public Tier createTier() {
      return new EarlyLoadedMaterial.TierWithReach();
   }

   public class TierWithReach implements Tier {
      public int getUses() {
         return EarlyLoadedMaterial.this.durability;
      }

      public float getSpeed() {
         return 1.0F;
      }

      public float getAttackDamageBonus() {
         return EarlyLoadedMaterial.this.attack_damage_bonus;
      }

      public float getAttackSpeedBonus() {
         return EarlyLoadedMaterial.this.attack_speed_bonus;
      }

      public float getReachBonus() {
         return EarlyLoadedMaterial.this.reach_bonus;
      }

      public int getEnchantmentValue() {
         return EarlyLoadedMaterial.this.enchantability;
      }

      public Ingredient getRepairIngredient() {
         return EarlyLoadedMaterial.this.createRepairIngredient(EarlyLoadedMaterial.this.repair_ingredient);
      }

      public TagKey<Block> getIncorrectBlocksForDrops() {
         return BlockTags.INCORRECT_FOR_STONE_TOOL;
      }
   }
}
