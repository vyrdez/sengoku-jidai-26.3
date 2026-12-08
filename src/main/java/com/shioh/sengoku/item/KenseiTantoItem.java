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

public class KenseiTantoItem extends TantoItem {
   public KenseiTantoItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, attackDamage, attackSpeed, reach, properties);
   }

   public long getStealthOneShotCooldownTicks() {
      return 60L;
   }

   public static Item createDiamond() {
      return new KenseiTantoItem(
         Tiers.DIAMOND,
         3.0F,
         -1.3F,
         0.25,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("tanto_of_tamatori_hime")))
            .rarity(Rarity.RARE)
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_TANTO_DIAMOND)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   public static Item createNetherite() {
      return new KenseiTantoItem(
         Tiers.NETHERITE,
         3.0F,
         -1.2F,
         0.5,
         new Properties()
            .setId(ResourceKey.create(Registries.ITEM, sengokuFabric.asId("netherite_tanto_of_tamatori_hime")))
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_TANTO_NETHERITE)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }
}
