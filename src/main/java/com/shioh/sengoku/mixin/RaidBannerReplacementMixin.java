package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PatrollingMonster.class)
public abstract class RaidBannerReplacementMixin {
   @Inject(method = "setItemSlot", at = @At("HEAD"), cancellable = true)
   private void replacePatrolBanner(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
      if (slot == EquipmentSlot.HEAD && stack.getItem() == Items.BANNER.white()) {
         PatrollingMonster entity = (PatrollingMonster)(Object)this;
         ItemStack redBanner = new ItemStack(Items.BANNER.red());
         entity.setItemSlot(slot, redBanner);
         ci.cancel();
      }
   }
}
