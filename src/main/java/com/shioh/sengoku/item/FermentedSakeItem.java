package com.shioh.sengoku.item;

import com.shioh.sengoku.init.SakeItemReg;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

public class FermentedSakeItem extends Item {
   public FermentedSakeItem(Properties props) {
      super(props.stacksTo(16).food(new Builder().nutrition(6).saturationModifier(0.1F).alwaysEdible().build()));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, display, tooltip, flag);

      try {
         tooltip.accept(Component.translatable("item.sengoku.fermented_sake.tooltip").withStyle(ChatFormatting.GRAY));
      } catch (Throwable var6) {
      }
   }

   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.DRINK;
   }

   public int getUseDuration(ItemStack stack) {
      return 32;
   }

   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
      if (entity instanceof Player player) {
         if (!world.isClientSide()) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
            if (stack.getItem() == SakeItemReg.FERMENTED_SAKE_HEALING) {
               player.heal(4.0F);
            }
         }

         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            if (stack.isEmpty()) {
               return new ItemStack(Items.GLASS_BOTTLE);
            }

            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(bottle)) {
               if (world instanceof ServerLevel sl) { player.spawnAtLocation(sl, bottle); }
            }
         }
      }

      return stack;
   }
}
