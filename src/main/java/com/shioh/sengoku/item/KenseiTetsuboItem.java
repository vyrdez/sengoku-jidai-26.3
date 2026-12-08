package com.shioh.sengoku.item;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.PostureValues;
import com.shioh.sengoku.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.util.Unit;

public class KenseiTetsuboItem extends TetsuboItem {
   public KenseiTetsuboItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, attackDamage, attackSpeed, reach, properties);
   }

   public static Item createDiamond() {
      return new KenseiTetsuboItem(
         Tiers.DIAMOND,
         6.0F,
         -2.5F,
         0.5,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("tetsubo_of_the_hatamoto")))
            .rarity(Rarity.RARE)
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_TETSUBO_DIAMOND)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   public static Item createNetherite() {
      return new KenseiTetsuboItem(
         Tiers.NETHERITE,
         6.0F,
         -2.4F,
         1.0,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("netherite_tetsubo_of_the_hatamoto")))
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_TETSUBO_NETHERITE)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }
}
