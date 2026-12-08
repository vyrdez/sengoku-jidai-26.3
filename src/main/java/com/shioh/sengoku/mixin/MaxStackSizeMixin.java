package com.shioh.sengoku.mixin;

import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInstance.class)
public interface MaxStackSizeMixin {
   @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
   private void increaseDefaultStackSize(CallbackInfoReturnable<Integer> cir) {
      if ((Object)this instanceof ItemStack) {
         Integer original = (Integer)cir.getReturnValue();
         if (original != null && original == 64) {
            cir.setReturnValue(99);
         }
      }
   }
}
