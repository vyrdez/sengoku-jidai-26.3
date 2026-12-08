package com.shioh.sengoku.item;

import com.shioh.sengoku.init.SakeItemReg;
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

public class SakeBottleItem extends Item {
   public SakeBottleItem(Properties props) {
      super(props.food(new Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible().build()).stacksTo(16));
   }

   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.DRINK;
   }

   public int getUseDuration(ItemStack stack) {
      return 32;
   }

   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
      Item consumed = stack.getItem();
      ItemStack result = super.finishUsingItem(stack, world, entity);
      if (entity instanceof Player player) {
         if (!world.isClientSide()) {
            if (consumed == SakeItemReg.SAKE_HEALING) {
               player.heal(4.0F);
            } else if (consumed == SakeItemReg.SAKE_REGEN) {
               player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
            } else if (consumed == SakeItemReg.SAKE_SWIFTNESS) {
               player.addEffect(new MobEffectInstance(MobEffects.SPEED, 600, 1));
            } else if (consumed == SakeItemReg.SAKE_LEAPING) {
               player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 600, 1));
            } else if (consumed == SakeItemReg.SAKE_FIRE_RESIST) {
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
            } else if (consumed == SakeItemReg.SAKE_INVISIBILITY) {
               player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 600, 0));
            } else if (consumed == SakeItemReg.SAKE_SLOW_FALLING) {
               player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0));
            } else if (consumed == SakeItemReg.SAKE_ABSORPTION) {
               player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 0));
            } else if (consumed == SakeItemReg.SAKE_WATER_BREATHING) {
               player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 600, 0));
            } else if (consumed == SakeItemReg.SAKE_LUCK) {
               player.addEffect(new MobEffectInstance(MobEffects.LUCK, 1200, 0));
            } else {
               player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 400, 0));
            }

            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 400, 0));
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
         }

         if (player instanceof Player) {
            if (result.isEmpty()) {
               return new ItemStack(Items.GLASS_BOTTLE);
            }

            ItemStack empty = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(empty)) {
               if (world instanceof ServerLevel sl) { player.spawnAtLocation(sl, empty); }
            }
         }
      }

      return result;
   }
}
