package com.shioh.sengoku.mixin;

import com.shioh.sengoku.item.FermentedSakeItem;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInstance.class)
public interface FermentedSakeStackSizeMixin {
   @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
   private void limitFermentedSakeStackSize(CallbackInfoReturnable<Integer> cir) {
      if ((Object)this instanceof ItemStack self && self.getItem() instanceof FermentedSakeItem) {
         cir.setReturnValue(16);
      }
   }
}
