package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpreadingSnowyBlock.class)
public class SnowLayerGrassPreservationMixin {
   @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
   private void preventSnowGrassToDirtConversion(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
      BlockState aboveState = level.getBlockState(pos.above());
      if (aboveState.getBlock() instanceof SnowLayerBlock) {
         ci.cancel();
      }
   }
}
