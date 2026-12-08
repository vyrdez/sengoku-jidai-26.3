package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.item.ShinobiArmorItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(net.minecraft.world.entity.LivingEntity.class)
public abstract class PlayerRendererArmorHideMixin {
   @Inject(method = "getItemBySlot", at = @At("RETURN"), cancellable = true)
   private void sengoku$hideShinobiArmor(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
      if ((Object)this instanceof Player player && player.isInvisible() && player.level().isClientSide()) {
         ItemStack stack = cir.getReturnValue();
         if (stack != null && stack.getItem() instanceof ShinobiArmorItem) {
            cir.setReturnValue(ItemStack.EMPTY);
         }
      }
   }
}
