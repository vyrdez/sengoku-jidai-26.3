package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrapDoorBlock.class)
public class TrapDoorRedstoneStiffMixin {
   @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true)
   private void onNeighborChanged(
      BlockState state, Level level, BlockPos pos, Block neighborBlock, Orientation orientation, boolean movedByPiston, CallbackInfo ci
   ) {
      try {
         if (state.getProperties().contains(com.shioh.sengoku.util.TrapdoorStiffProperties.STIFF)) {
            Boolean stiff = (Boolean)state.getValue(com.shioh.sengoku.util.TrapdoorStiffProperties.STIFF);
            if (stiff != null && stiff) {
               ci.cancel();
            }
         }
      } catch (Throwable var9) {
      }
   }
}
