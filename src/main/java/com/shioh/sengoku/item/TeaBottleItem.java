package com.shioh.sengoku.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class TeaBottleItem extends Item {
   public TeaBottleItem(Properties props) {
      super(props.food(new Builder().nutrition(6).saturationModifier(0.1F).alwaysEdible().build()).stacksTo(16));
   }

   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.DRINK;
   }

   public int getUseDuration(ItemStack stack) {
      return 40;
   }

   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
      ItemStack result = super.finishUsingItem(stack, world, entity);
      if (entity instanceof Player player && !world.isClientSide()) {
         player.addEffect(new MobEffectInstance(MobEffects.HASTE, 3900, 0));
      }

      if (entity instanceof Player player) {
         if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
         }

         ItemStack empty = new ItemStack(Items.GLASS_BOTTLE);
         if (!player.getInventory().add(empty)) {
            if (world instanceof ServerLevel sl) { player.spawnAtLocation(sl, empty); }
         }
      }

      return result;
   }
}
