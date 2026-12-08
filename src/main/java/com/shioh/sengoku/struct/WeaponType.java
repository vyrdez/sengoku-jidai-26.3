package com.shioh.sengoku.struct;

import com.shioh.sengoku.item.KanaboItem;
import com.shioh.sengoku.item.NaginataItem;
import com.shioh.sengoku.item.OdachiItem;
import com.shioh.sengoku.item.TantoItem;
import com.shioh.sengoku.item.TetsuboItem;
import com.shioh.sengoku.item.YariItem;
import com.shioh.sengoku.materialpack.EarlyLoadedMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;

public enum WeaponType {
   TANTO("tanto", 1.0F, -1.6F, 0.0, 15, TantoItem::new),
   TETSUBO("tetsubo", 5.0F, -2.8F, 0.0, 29, TetsuboItem::new),
   KANABO("kanabo", 4.0F, -3.0F, 0.0, 35, KanaboItem::new),
   NAGINATA("naginata", 3.0F, -2.8F, 2.0, 24, NaginataItem::new),
   YARI("yari", 2.0F, -2.5F, 1.25, 22, YariItem::new),
   ODACHI("odachi", 5.0F, -3.2F, 1.25, 35, OdachiItem::new);

   private final String id;
   private final float baseDamage;
   private final float baseSpeed;
   private final double baseReach;
   private final int basePoise;
   private final WeaponType.WeaponFactory factory;

   WeaponType(String id, float baseDamage, float baseSpeed, double baseReach, int basePoise, WeaponType.WeaponFactory factory) {
      this.id = id;
      this.baseDamage = baseDamage;
      this.baseSpeed = baseSpeed;
      this.baseReach = baseReach;
      this.basePoise = basePoise;
      this.factory = factory;
   }

   public String getId() {
      return this.id;
   }

   public float getBaseDamage() {
      return this.baseDamage;
   }

   public float getBaseSpeed() {
      return this.baseSpeed;
   }

   public double getBaseReach() {
      return this.baseReach;
   }

   public int getBasePoise() {
      return this.basePoise;
   }

   public Item create(Tier material, float damageModifier, float speedModifier, float reachModifier, Properties properties) {
      float extraSpeed = speedModifier;
      double extraReach = reachModifier;
      if (material instanceof EarlyLoadedMaterial.TierWithReach) {
         extraSpeed += ((EarlyLoadedMaterial.TierWithReach)material).getAttackSpeedBonus();
         extraReach += ((EarlyLoadedMaterial.TierWithReach)material).getReachBonus();
      }

      return this.factory.create(material, this.baseDamage + damageModifier, this.baseSpeed + extraSpeed, this.baseReach + extraReach, properties);
   }

   public static float getDamageModifier(WeaponType type, Tier material) {
      if (type == TANTO && material == Tiers.GOLD) {
         return 0.0F;
      }

      if (type == TETSUBO) {
         if (material == Tiers.WOOD) {
            return -2.0F;
         } else if (material == Tiers.STONE) {
            return -1.0F;
         } else {
            return material == Tiers.GOLD ? -1.0F : -1.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public static float getSpeedModifier(WeaponType type, Tier material) {
      if (type == TANTO && material == Tiers.GOLD) {
         return 1.0F;
      }

      if (type == TETSUBO) {
         if (material == Tiers.WOOD) {
            return 0.4F;
         } else if (material == Tiers.STONE) {
            return 0.2F;
         } else if (material == Tiers.GOLD) {
            return 0.6F;
         } else {
            return material == Tiers.NETHERITE ? 0.2F : 0.1F;
         }
      } else {
         if (type == KANABO || type == NAGINATA || type == ODACHI) {
            if (material == Tiers.DIAMOND) {
               return 0.1F;
            }

            if (material == Tiers.NETHERITE) {
               return 0.15F;
            }
         }

         return 0.0F;
      }
   }

   public static float getReachModifier(WeaponType type, Tier material) {
      return 0.0F;
   }

   @FunctionalInterface
   public interface WeaponFactory {
      Item create(Tier var1, float var2, float var3, double var4, Properties var6);
   }
}
