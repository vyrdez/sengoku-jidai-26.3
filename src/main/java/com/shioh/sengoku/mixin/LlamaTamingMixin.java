package com.shioh.sengoku.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public class LlamaTamingMixin {
   @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
   private void handleWheatTaming(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      AbstractHorse horse = (AbstractHorse)(Object)this;
      if (horse instanceof Llama llama) {
         if (player.getItemInHand(hand).is(Items.WHEAT)) {
            if (!llama.isBaby()) {
               llama.level().broadcastEntityEvent(llama, (byte)4);
               if (!player.isCreative()) {
                  player.getItemInHand(hand).shrink(1);
               }

               cir.setReturnValue(InteractionResult.SUCCESS);
            }
         }
      }
   }
}
