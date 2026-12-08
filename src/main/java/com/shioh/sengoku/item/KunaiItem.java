package com.shioh.sengoku.item;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.KunaiEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class KunaiItem extends Item {
   private final double damage;

   public KunaiItem(double damage, Properties properties) {
      super(properties);
      this.damage = damage;
   }

   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1) {
         return InteractionResult.FAIL;
      }

      player.startUsingItem(hand);
      return InteractionResult.CONSUME;
   }

   public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int chargeTime = this.getUseDuration(stack, entity) - timeLeft;
         if (chargeTime < 3) {
            return false;
         }

         if (!level.isClientSide()) {
            stack.hurtAndBreak(1, player, entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            KunaiEntity kunai = new KunaiEntity(level, player, stack);
            kunai.setOwner(player);
            float power = Math.min(chargeTime / 80.0F, 1.0F);
            float velocity = power * 2.5F;
            kunai.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
            if (power == 1.0F) {
               kunai.setCritArrow(true);
            }

            kunai.pickup = player.getAbilities().instabuild ? Pickup.CREATIVE_ONLY : Pickup.ALLOWED;
            boolean spawned = level.addFreshEntity(kunai);
            sengokuFabric.LOGGER.info("Spawning kunai entity. Success: {}, Velocity: {}", spawned, velocity);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild && stack.isEmpty()) {
               player.getInventory().removeItem(stack);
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

   public double getDamage() {
      return this.damage;
   }
}
