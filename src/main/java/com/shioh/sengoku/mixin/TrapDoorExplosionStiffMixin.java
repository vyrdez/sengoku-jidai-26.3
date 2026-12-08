package com.shioh.sengoku.mixin;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrapDoorBlock.class)
public class TrapDoorExplosionStiffMixin {
   @Inject(method = "onExplosionHit", at = @At("HEAD"), cancellable = true)
   private void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer, CallbackInfo ci) {
      try {
         if (state.getProperties().contains(com.shioh.sengoku.util.TrapdoorStiffProperties.STIFF)) {
            Boolean stiff = (Boolean)state.getValue(com.shioh.sengoku.util.TrapdoorStiffProperties.STIFF);
            if (stiff != null && stiff) {
               ci.cancel();
            }
         }
      } catch (Throwable var8) {
      }
   }
}
