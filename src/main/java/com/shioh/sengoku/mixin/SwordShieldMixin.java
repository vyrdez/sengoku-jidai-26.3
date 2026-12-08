package com.shioh.sengoku.mixin;

import net.minecraft.tags.ItemTags;
import com.shioh.sengoku.item.SweeplessItem;
import com.shioh.sengoku.system.PostureHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class SwordShieldMixin {
   private boolean isBlockable(ItemStack stack) {
      return (stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS))
         || (stack.getItem() instanceof AxeItem || stack.is(ItemTags.AXES))
         || stack.getItem() instanceof MaceItem
         || stack.getItem() instanceof SweeplessItem;
   }

   private boolean offhandWantsPriority(ItemStack offHand) {
      if (offHand.isEmpty()) {
         return false;
      } else {
         return offHand.getItem() instanceof ShieldItem ? true : !this.isBlockable(offHand);
      }
   }

   @Inject(method = "use", at = @At("HEAD"), cancellable = true)
   private void sengoku$use(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      ItemStack stack = player.getItemInHand(hand);
      if (this.isBlockable(stack)) {
         ItemStack mainHand = player.getMainHandItem();
         ItemStack offHand = player.getOffhandItem();
         if (mainHand.getItem() instanceof ShieldItem || offHand.getItem() instanceof ShieldItem) {
            return;
         }

         if (hand == InteractionHand.MAIN_HAND && this.offhandWantsPriority(offHand)) {
            return;
         }

         if (PostureHandler.isGuardBroken(player)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
         }

         player.startUsingItem(hand);
         cir.setReturnValue(InteractionResult.CONSUME);
      }
   }

   @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
   private void sengoku$getUseAnimation(ItemStack stack, CallbackInfoReturnable<ItemUseAnimation> cir) {
      if (this.isBlockable(stack)) {
         cir.setReturnValue(ItemUseAnimation.BLOCK);
      }
   }

   @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
   private void sengoku$getUseDuration(ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
      if (this.isBlockable(stack)) {
         if (entity instanceof Player p && PostureHandler.isGuardBroken(p)) {
            cir.setReturnValue(0);
            return;
         }

         cir.setReturnValue(72000);
      }
   }
}
