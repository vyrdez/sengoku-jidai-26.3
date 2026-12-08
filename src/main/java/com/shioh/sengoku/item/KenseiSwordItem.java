package com.shioh.sengoku.item;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.PostureValues;
import com.shioh.sengoku.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.util.Unit;

public class KenseiSwordItem extends BasicWeaponItem {
   public KenseiSwordItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, BlockTags.SWORD_EFFICIENT, attackDamage, attackSpeed, reach, properties);
   }

   public static Item createDiamondSword() {
      return new KenseiSwordItem(
         Tiers.DIAMOND,
         6.0F,
         -2.2F,
         1.0,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("blade_of_the_kensei")))
            .rarity(Rarity.RARE)
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_SWORD_DIAMOND)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   public static Item createNetheriteSword() {
      return new KenseiSwordItem(
         Tiers.NETHERITE,
         6.0F,
         -2.1F,
         1.5,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("netherite_blade_of_the_kensei")))
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_SWORD_NETHERITE)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }
}
