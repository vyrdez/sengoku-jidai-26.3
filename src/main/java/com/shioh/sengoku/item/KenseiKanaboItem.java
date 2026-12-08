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

public class KenseiKanaboItem extends KanaboItem {
   public KenseiKanaboItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, attackDamage, attackSpeed, reach, properties);
   }

   public static Item createDiamond() {
      return new KenseiKanaboItem(
         Tiers.DIAMOND,
         6.0F,
         -2.7F,
         0.5,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("kanabo_of_otakemaru")))
            .rarity(Rarity.RARE)
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_KANABO_DIAMOND)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   public static Item createNetherite() {
      return new KenseiKanaboItem(
         Tiers.NETHERITE,
         6.0F,
         -2.6F,
         1.0,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("netherite_kanabo_of_otakemaru")))
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_KANABO_NETHERITE)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }
}
