package com.shioh.sengoku.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemStack.class)
public abstract class ItemStackSetCountClampMixin {
   @ModifyVariable(method = "setCount", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private int sengoku$clampSetCount(int count) {
      return Math.min(99, count);
   }
}
