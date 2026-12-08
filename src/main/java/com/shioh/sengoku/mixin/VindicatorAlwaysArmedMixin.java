package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class VindicatorAlwaysArmedMixin {
   @Inject(method = "aiStep", at = @At("HEAD"))
   private void sengoku$alwaysCarryAxe(CallbackInfo ci) {
      Mob self = (Mob)(Object)this;
      if (self instanceof Vindicator vindicator && !vindicator.level().isClientSide() && vindicator.getMainHandItem().isEmpty()) {
         vindicator.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
         vindicator.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      }
   }
}
