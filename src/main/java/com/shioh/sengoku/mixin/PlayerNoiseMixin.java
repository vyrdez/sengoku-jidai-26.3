package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.PlayerNoiseTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerNoiseMixin {
   @Unique
   private boolean sengoku$wasSprinting = false;
   @Unique
   private int sengoku$useItemTicks = 0;

   @Inject(method = "tick", at = @At("TAIL"))
   private void trackHornNoise(CallbackInfo ci) {
      Player player = (Player)(Object)this;
      if (!player.level().isClientSide()) {
         int currentTicks = player.getUseItemRemainingTicks();
         if (this.sengoku$useItemTicks > 0 && currentTicks == 0) {
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof InstrumentItem) {
               PlayerNoiseTracker.getInstance().addNoise(player, 3.0F);
            }
         }

         this.sengoku$useItemTicks = currentTicks;
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void trackNoise(CallbackInfo ci) {
      Player player = (Player)(Object)this;
      if (!player.level().isClientSide()) {
         boolean isSprinting = player.isSprinting();
         if (isSprinting && !this.sengoku$wasSprinting) {
            PlayerNoiseTracker.getInstance().addNoise(player, 1.0F);
         }

         this.sengoku$wasSprinting = isSprinting;
         if (isSprinting && player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            PlayerNoiseTracker.getInstance().addNoise(player, 0.1F);
         }
      }
   }

   @Inject(method = "hurtServer", at = @At("HEAD"))
   private void trackDamageNoise(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      Player player = (Player)(Object)this;
      if (!player.level().isClientSide()) {
         if (amount > 0.0F) {
            PlayerNoiseTracker.getInstance().addNoise(player, 2.0F);
         }
      }
   }
}
