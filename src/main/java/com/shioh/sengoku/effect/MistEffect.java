package com.shioh.sengoku.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class MistEffect extends MobEffect {
   public MistEffect() {
      super(MobEffectCategory.NEUTRAL, 12632256);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      return true;
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return false;
   }

   public boolean isInstantenous() {
      return false;
   }
}
