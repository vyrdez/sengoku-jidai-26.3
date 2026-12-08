package com.shioh.sengoku.item;

import com.shioh.sengoku.entity.KunaiEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

public class ThrowableTippedArrow extends Item {
   public ThrowableTippedArrow(Properties properties) {
      super(properties);
   }

   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (!itemstack.has(DataComponents.POTION_CONTENTS)) {
         itemstack.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      }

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
            KunaiEntity kunai = new KunaiEntity(level, player, stack.copyWithCount(1));
            float power = Math.min(chargeTime / 20.0F, 1.0F);
            float velocity = power * 2.5F;
            kunai.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
            kunai.pickup = player.getAbilities().instabuild ? Pickup.CREATIVE_ONLY : Pickup.DISALLOWED;
            if (power == 1.0F) {
               kunai.setCritArrow(true);
            }

            level.addFreshEntity(kunai);
            level.playSound(
               null,
               player.getX(),
               player.getY(),
               player.getZ(),
               SoundEvents.SNOWBALL_THROW,
               SoundSource.PLAYERS,
               0.5F,
               0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
            );
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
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
