package com.shioh.sengoku.mixin;

import com.shioh.sengoku.platform.ItemExtension;
import com.shioh.sengoku.platform.Services;
import com.shioh.sengoku.util.AllowDenyPass;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public class EnchantmentMixin {
   @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
   private void bw$customAllowDisallowEnchantments1(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
      this.bw$checkEnchantability(itemStack, cir);
   }

   @Inject(method = "isPrimaryItem", at = @At("HEAD"), cancellable = true)
   private void bw$customAllowDisallowEnchantments2(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
      this.bw$checkEnchantability(itemStack, cir);
   }

   @Inject(method = "isSupportedItem", at = @At("HEAD"), cancellable = true)
   private void bw$customAllowDisallowEnchantments3(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
      this.bw$checkEnchantability(itemStack, cir);
   }

   @Unique
   private void bw$checkEnchantability(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
      if (itemStack.getItem() instanceof ItemExtension itemExtension) {
         Services.PLATFORM
            .getCurrentRegistryAccess()
            .lookup(Registries.ENCHANTMENT)
            .ifPresent(enchantmentRegistry -> enchantmentRegistry.getResourceKey((Enchantment)(Object)this).ifPresent(resourceKey -> {
               AllowDenyPass result = itemExtension.bw$canEnchant(itemStack, enchantmentRegistry.getOrThrow(resourceKey));
               if (result != AllowDenyPass.PASS) {
                  cir.setReturnValue(result == AllowDenyPass.ALLOW);
               }
            }));
      }
   }
}
