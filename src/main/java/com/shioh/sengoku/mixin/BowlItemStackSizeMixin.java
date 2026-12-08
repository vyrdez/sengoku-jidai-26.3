package com.shioh.sengoku.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInstance.class)
public interface BowlItemStackSizeMixin {
   @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
   private void allowStackableBowlItems(CallbackInfoReturnable<Integer> cir) {
      if ((Object)this instanceof ItemStack self) {
         Item item = self.getItem();
         if (item == Items.MUSHROOM_STEW || item == Items.RABBIT_STEW || item == Items.BEETROOT_SOUP || item == Items.SUSPICIOUS_STEW) {
            cir.setReturnValue(16);
         }
      }
   }
}
