package com.shioh.sengoku.mixin;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Item.Properties.class)
public class KamaBuffMixin {
   @ModifyVariable(method = "hoe", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private float buffHoeDamage(float attackDamage) {
      return attackDamage + 2.0F;
   }
}
