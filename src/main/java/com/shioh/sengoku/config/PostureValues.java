package com.shioh.sengoku.config;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;

public final class PostureValues {
   public static final int TANTO = 15;
   public static final int TETSUBO = 29;
   public static final int KANABO = 35;
   public static final int NAGINATA = 24;
   public static final int YARI = 22;
   public static final int ODACHI = 35;
   public static final double TIER_WOOD_GOLD = 0.35;
   public static final double TIER_STONE = 0.55;
   public static final double TIER_IRON = 0.85;
   public static final double TIER_DIAMOND = 1.0;
   public static final double TIER_NETHERITE = 1.2;
   public static final int VANILLA_WOOD_GOLD_BASE = 12;
   public static final int VANILLA_STONE_BASE = 18;
   public static final int VANILLA_IRON_BASE = 24;
   public static final int VANILLA_DIAMOND_BASE = 30;
   public static final int VANILLA_NETHERITE_BASE = 36;
   public static final int VANILLA_AXE_BONUS = 6;
   public static final int KENSEI_BONUS_DIAMOND = 8;
   public static final int KENSEI_BONUS_NETHERITE = 12;
   public static final int KENSEI_SWORD_DIAMOND = getKenseiScaledPosture(24, Tiers.DIAMOND);
   public static final int KENSEI_SWORD_NETHERITE = getKenseiScaledPosture(24, Tiers.NETHERITE);
   public static final int KENSEI_AXE_DIAMOND = getKenseiScaledPosture(30, Tiers.DIAMOND);
   public static final int KENSEI_AXE_NETHERITE = getKenseiScaledPosture(30, Tiers.NETHERITE);
   public static final int KENSEI_TANTO_DIAMOND = getKenseiScaledPosture(15, Tiers.DIAMOND);
   public static final int KENSEI_TANTO_NETHERITE = getKenseiScaledPosture(15, Tiers.NETHERITE);
   public static final int KENSEI_TETSUBO_DIAMOND = getKenseiScaledPosture(29, Tiers.DIAMOND);
   public static final int KENSEI_TETSUBO_NETHERITE = getKenseiScaledPosture(29, Tiers.NETHERITE);
   public static final int KENSEI_KANABO_DIAMOND = getKenseiScaledPosture(35, Tiers.DIAMOND);
   public static final int KENSEI_KANABO_NETHERITE = getKenseiScaledPosture(35, Tiers.NETHERITE);
   public static final int KENSEI_NAGINATA_DIAMOND = getKenseiScaledPosture(24, Tiers.DIAMOND);
   public static final int KENSEI_NAGINATA_NETHERITE = getKenseiScaledPosture(24, Tiers.NETHERITE);
   public static final int KENSEI_YARI_DIAMOND = getKenseiScaledPosture(22, Tiers.DIAMOND);
   public static final int KENSEI_YARI_NETHERITE = getKenseiScaledPosture(22, Tiers.NETHERITE);
   public static final int KENSEI_ODACHI_DIAMOND = getKenseiScaledPosture(35, Tiers.DIAMOND);
   public static final int KENSEI_ODACHI_NETHERITE = getKenseiScaledPosture(35, Tiers.NETHERITE);
   public static final int VANILLA_TRIDENT = 34;
   public static final int VANILLA_MACE = 58;

   private PostureValues() {
   }

   public static int getScaledPosture(int ironBase, Tier tier) {
      double multiplier;
      if (tier == Tiers.WOOD || tier == Tiers.GOLD) {
         multiplier = 0.35;
      } else if (tier == Tiers.STONE) {
         multiplier = 0.55;
      } else if (tier == Tiers.DIAMOND) {
         multiplier = 1.0;
      } else if (tier == Tiers.NETHERITE) {
         multiplier = 1.2;
      } else {
         multiplier = 0.85;
      }

      return Math.max(1, (int)Math.round(ironBase * multiplier));
   }

   public static int getKenseiScaledPosture(int ironBase, Tier tier) {
      int scaled = getScaledPosture(ironBase, tier);
      if (tier == Tiers.DIAMOND) {
         return scaled + 8;
      } else {
         return tier == Tiers.NETHERITE ? scaled + 12 : scaled;
      }
   }
}
