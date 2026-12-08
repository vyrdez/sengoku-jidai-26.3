package com.shioh.sengoku.villager;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public class VillagerTradeLoader {
   public interface ItemListing {
      MerchantOffer getOffer(Entity trader, RandomSource rand);
   }

   public static void init() {
      // In 26.3 vanilla villager trades are datapack driven
   }

   public static class EmeraldsForItemsTrade implements ItemListing {
      private final Item tradeItem;
      private final int itemQuantity;
      private final int emeraldCount;
      private final int maxUses;
      private final int xpValue;
      private final float priceMultiplier;

      public EmeraldsForItemsTrade(Item tradeItem, int itemQuantity, int emeraldCount, int maxUses, int xpValue) {
         this.tradeItem = tradeItem;
         this.itemQuantity = itemQuantity;
         this.emeraldCount = emeraldCount;
         this.maxUses = maxUses;
         this.xpValue = xpValue;
         this.priceMultiplier = 0.05F;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource rand) {
         return new MerchantOffer(
            new ItemCost(this.tradeItem, this.itemQuantity), new ItemStack(Items.EMERALD, this.emeraldCount), this.maxUses, this.xpValue, this.priceMultiplier
         );
      }
   }

   public static class ItemsForEmeraldsTrade implements ItemListing {
      private final ItemStack sellingItem;
      private final int emeraldCount;
      private final int sellingItemCount;
      private final int maxUses;
      private final int xpValue;
      private final float priceMultiplier;

      public ItemsForEmeraldsTrade(ItemStack sellingItem, int emeraldCount, int sellingItemCount, int maxUses, int xpValue, float priceMultiplier) {
         this.sellingItem = sellingItem;
         this.emeraldCount = emeraldCount;
         this.sellingItemCount = sellingItemCount;
         this.maxUses = maxUses;
         this.xpValue = xpValue;
         this.priceMultiplier = priceMultiplier;
      }

      public MerchantOffer getOffer(Entity trader, RandomSource rand) {
         return new MerchantOffer(
            new ItemCost(Items.EMERALD, this.emeraldCount),
            new ItemStack(this.sellingItem.getItem(), this.sellingItemCount),
            this.maxUses,
            this.xpValue,
            this.priceMultiplier
         );
      }
   }
}
