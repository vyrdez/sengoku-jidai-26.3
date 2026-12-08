package com.shioh.sengoku.mixin;

import com.shioh.sengoku.item.SweeplessItem;
import com.shioh.sengoku.mixinutil.PlayerEntityAccessor;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerEntityMixin implements PlayerEntityAccessor {
   @Unique
   protected float basic_weapons$attackCooldownProgress = 0.0F;

   @Shadow
   public abstract float getAttackStrengthScale(float var1);

   @Override
   public float bw$getCooldown(float baseTime) {
      return this.basic_weapons$attackCooldownProgress;
   }

   @Inject(method = "attack", at = @At("HEAD"))
   private void retrieveCooldownEarly(Entity target, CallbackInfo ci) {
      this.basic_weapons$attackCooldownProgress = this.getAttackStrengthScale(0.5F);
   }

   @Inject(method = "isSweepAttack", at = @At("HEAD"), cancellable = true)
   private void preventSweepingForSweeplessItems(boolean fullStrength, boolean isCritical, boolean isKnockback, CallbackInfoReturnable<Boolean> cir) {
      Player self = (Player)(Object)this;
      if (!self.getMainHandItem().is(ItemTags.SWORDS) && self.getMainHandItem().getItem() instanceof SweeplessItem) {
         cir.setReturnValue(false);
      }
   }
}
