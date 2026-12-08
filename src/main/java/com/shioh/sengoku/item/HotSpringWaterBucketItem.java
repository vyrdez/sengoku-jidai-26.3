package com.shioh.sengoku.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

public class HotSpringWaterBucketItem extends BucketItem {
   public HotSpringWaterBucketItem(Fluid fluid, Properties properties) {
      super(fluid, properties);
   }

   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemStack = player.getItemInHand(hand);
      if (player.isCrouching() && !level.isClientSide()) {
         player.addEffect(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, 1));
         player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 0));
         player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0));
         level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
         if (level instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 10; i++) {
               serverLevel.sendParticles(
                  ParticleTypes.CLOUD,
                  player.getX() + (level.random.nextDouble() - 0.5) * 2.0,
                  player.getY() + 1.0 + level.random.nextDouble(),
                  player.getZ() + (level.random.nextDouble() - 0.5) * 2.0,
                  1,
                  0.0,
                  0.05,
                  0.0,
                  0.02
               );
            }
         }

         player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.BUCKET)));
         return InteractionResult.SUCCESS;
      } else {
         return super.use(level, player, hand);
      }
   }
}
