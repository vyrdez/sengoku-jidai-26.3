package com.shioh.sengoku.system;

import com.shioh.sengoku.item.KanaboItem;
import com.shioh.sengoku.item.NaginataItem;
import com.shioh.sengoku.item.OdachiItem;
import com.shioh.sengoku.item.TantoItem;
import com.shioh.sengoku.item.TetsuboItem;
import com.shioh.sengoku.item.YariItem;
import com.shioh.sengoku.struct.WeaponType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TridentItem;

public final class WeaponPostureStats {
   private static final int DEFAULT_POSTURE = 36;
   private static final int MIN_POSTURE = 0;
   private static final int MAX_POSTURE = 50;
   private static final float MOB_HEALTH_SCALE_BASE = 1.85F;
   private static final float MOB_HEALTH_SCALE_DIVISOR = 50.0F;
   private static final float MIN_MOB_HEALTH_MULTIPLIER = 0.8F;
   private static final float MAX_MOB_HEALTH_MULTIPLIER = 4.0F;
   private static final float ARMOR_SCALE_PER_POINT = 0.035F;
   private static final float MIN_ARMOR_MULTIPLIER = 1.0F;
   private static final float MAX_ARMOR_MULTIPLIER = 3.7F;
   public static final int HARD_MAX_MOB_POSTURE = 220;

   private WeaponPostureStats() {
   }

   public static int getMaxPosture(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         float base = resolveTypeBase(stack);
         float materialMultiplier = resolveTierMultiplier(stack);
         int computed = Math.round(base * materialMultiplier);
         return Math.max(0, Math.min(50, computed));
      } else {
         return 36;
      }
   }

   public static int getMobMaxPosture(ItemStack stack, float maxHealth) {
      return getMobMaxPosture(stack, maxHealth, 0.0F);
   }

   public static int getMobMaxPosture(ItemStack stack, float maxHealth, float armorValue) {
      int weaponPosture = getMaxPosture(stack);
      float healthMultiplier = 1.85F + Math.max(1.0F, maxHealth) / 50.0F;
      healthMultiplier = Math.max(0.8F, Math.min(4.0F, healthMultiplier));
      float armorMultiplier = 1.0F + Math.max(0.0F, armorValue) * 0.035F;
      armorMultiplier = Math.max(1.0F, Math.min(3.7F, armorMultiplier));
      int computed = Math.round(weaponPosture * healthMultiplier * armorMultiplier);
      return Math.max(0, computed);
   }

   private static float resolveTypeBase(ItemStack stack) {
      Item item = stack.getItem();
      String itemId = item.toString().toLowerCase();
      if (item instanceof TantoItem || itemId.contains("tanto")) {
         return 15.0F;
      } else if (item instanceof TetsuboItem || itemId.contains("tetsubo")) {
         return 29.0F;
      } else if (item instanceof KanaboItem || itemId.contains("kanabo")) {
         return 35.0F;
      } else if (item instanceof MaceItem || itemId.contains("mace")) {
         return 58.0F;
      } else if (item instanceof NaginataItem || itemId.contains("naginata")) {
         return 24.0F;
      } else if (item instanceof YariItem || itemId.contains("yari") || itemId.contains("spear")) {
         return 22.0F;
      } else if (item instanceof OdachiItem || itemId.contains("odachi")) {
         return 35.0F;
      } else if (item instanceof AxeItem || itemId.contains("axe")) {
         return 30.0F;
      } else if (item instanceof TridentItem || itemId.contains("trident")) {
         return 34.0F;
      } else {
         return !(item instanceof SwordItem) && !itemId.contains("sword") && !itemId.contains("katana") && !itemId.contains("blade") ? 36.0F : 24.0F;
      }
   }

   private static float resolveTierMultiplier(ItemStack stack) {
      Tier tier = null;
      if (stack.getItem() instanceof TieredItem tieredItem) {
         tier = tieredItem.getTier();
      }

      if (tier == null) {
         String itemId = stack.getItem().toString().toLowerCase();
         if (itemId.contains("wood") || itemId.contains("wooden")) {
            tier = Tiers.WOOD;
         } else if (itemId.contains("gold")) {
            tier = Tiers.GOLD;
         } else if (itemId.contains("stone")) {
            tier = Tiers.STONE;
         } else if (itemId.contains("diamond")) {
            tier = Tiers.DIAMOND;
         } else if (itemId.contains("netherite")) {
            tier = Tiers.NETHERITE;
         } else {
            tier = Tiers.IRON;
         }
      }

      if (tier == Tiers.WOOD || tier == Tiers.GOLD) {
         return 0.35F;
      } else if (tier == Tiers.STONE) {
         return 0.55F;
      } else if (tier == Tiers.DIAMOND) {
         return 1.0F;
      } else {
         return tier == Tiers.NETHERITE ? 1.2F : 0.85F;
      }
   }

   private static float baseFromType(WeaponType type) {
      return type.getBasePoise() * 0.5F;
   }
}
