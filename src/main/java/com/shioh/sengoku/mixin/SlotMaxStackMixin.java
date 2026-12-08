package com.shioh.sengoku.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMaxStackMixin {
   @Shadow
   public Container container;

   @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true)
   private void increaseSlotMaxStackSize(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      if (!this.getClass().getName().contains("BrewingStandMenu$PotionSlot")) {
         Integer original = (Integer)cir.getReturnValue();
         if (original != null) {
            int stackCap = stack.getMaxStackSize();
            int containerCap = this.container.getMaxStackSize();
            if (original < stackCap && containerCap >= 64) {
               cir.setReturnValue(Math.min(99, stackCap));
            }
         }
      }
   }
}
