package com.shioh.sengoku.mixin;

import com.shioh.sengoku.system.WarmWaterSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class IceFormationMixin {
   @Inject(method = "tickPrecipitation", at = @At("HEAD"), cancellable = true)
   private void preventWarmWaterFreezing(BlockPos pos, CallbackInfo ci) {
      ServerLevel level = (ServerLevel)(Object)this;
      FluidState fluidState = level.getFluidState(pos);
      if (fluidState.isEmpty() || !fluidState.is(Fluids.WATER) || !WarmWaterSystem.isNearMagmaBlock(level, pos)) {
         BlockState blockState = level.getBlockState(pos);
         if ((blockState.is(Blocks.ICE) || blockState.is(Blocks.FROSTED_ICE)) && WarmWaterSystem.isNearMagmaBlock(level, pos)) {
            level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
         }
      }
   }
}
