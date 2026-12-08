package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
   @Accessor("life")
   int getLife();

   @Accessor("life")
   void setLife(int var1);

   @Invoker("isInGround")
   boolean sengoku$isInGround();
}
