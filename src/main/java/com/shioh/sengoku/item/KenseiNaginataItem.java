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

public class KenseiNaginataItem extends NaginataItem {
   public KenseiNaginataItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, attackDamage, attackSpeed, reach, properties);
   }

   public static Item createDiamond() {
      return new KenseiNaginataItem(
         Tiers.DIAMOND,
         5.0F,
         -2.5F,
         2.5,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("naginata_of_the_nobushi")))
            .rarity(Rarity.RARE)
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_NAGINATA_DIAMOND)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   public static Item createNetherite() {
      return new KenseiNaginataItem(
         Tiers.NETHERITE,
         5.0F,
         -2.4F,
         3.0,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("netherite_naginata_of_the_nobushi")))
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_NAGINATA_NETHERITE)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }
}
