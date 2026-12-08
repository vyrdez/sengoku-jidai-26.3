package com.shioh.sengoku.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;

public class RepairHintItem extends Item {
   private final String appliesTo;
   private final String ingredients;
   private final String title;
   private final String tooltipKey;
   private final boolean isSmithingTemplate;

   public RepairHintItem(Properties props, String appliesTo, String ingredients, String title) {
      super(props);
      this.appliesTo = appliesTo;
      this.ingredients = ingredients;
      this.title = title;
      this.tooltipKey = null;
      this.isSmithingTemplate = true;
   }

   public RepairHintItem(Properties props, String tooltipKey) {
      super(props);
      this.tooltipKey = tooltipKey;
      this.appliesTo = null;
      this.ingredients = null;
      this.title = null;
      this.isSmithingTemplate = false;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, display, tooltip, flag);
      if (this.isSmithingTemplate) {
         tooltip.accept(Component.translatable(this.title).withStyle(ChatFormatting.GRAY));
         tooltip.accept(
            Component.literal("  ")
               .append(Component.literal("Applies to: ").withStyle(ChatFormatting.GRAY))
               .append(Component.translatable(this.appliesTo).withStyle(ChatFormatting.BLUE))
         );
         tooltip.accept(
            Component.literal("  ")
               .append(Component.literal("Ingredients: ").withStyle(ChatFormatting.GRAY))
               .append(Component.translatable(this.ingredients).withStyle(ChatFormatting.BLUE))
         );
      } else {
         try {
            tooltip.accept(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
         } catch (Throwable var6) {
         }
      }
   }
}
