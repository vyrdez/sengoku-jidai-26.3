package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface SengokuAttackStrengthAccessor {
   @Accessor("attackStrengthTicker")
   void sengoku$setAttackStrengthTicker(int var1);
}
