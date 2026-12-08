package com.shioh.sengoku.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class ThrowableArrowItem extends ArrowItem {
   public ThrowableArrowItem(Properties properties) {
      super(properties);
   }

   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      player.startUsingItem(hand);
      return InteractionResult.CONSUME;
   }

   public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int chargeTime = this.getUseDuration(stack, entity) - timeLeft;
         if (chargeTime < 10) {
            return false;
         }

         if (!level.isClientSide()) {
            Arrow arrow = new Arrow(level, player, stack.copyWithCount(1), null);
            float power = Math.min(chargeTime / 20.0F, 1.0F);
            float velocity = power * 2.5F;
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
            arrow.pickup = player.getAbilities().instabuild ? Pickup.CREATIVE_ONLY : Pickup.ALLOWED;
            if (power == 1.0F) {
               arrow.setCritArrow(true);
            }

            level.addFreshEntity(arrow);
            level.playSound(
               null,
               player.getX(),
               player.getY(),
               player.getZ(),
               SoundEvents.ARROW_SHOOT,
               SoundSource.PLAYERS,
               1.0F,
               1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F
            );
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
               if (stack.isEmpty()) {
                  player.getInventory().removeItem(stack);
               }
            }
         }

         player.awardStat(Stats.ITEM_USED.get(this));
      }
      return true;
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.SPEAR;
   }
}
