package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelPreventDeadCoralMixin {
   @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
   private void onSetBlock(BlockPos pos, BlockState newState, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
      Level level = (Level)(Object)this;

      try {
         if (level != null
            && level.dimension() == Level.END
            && newState != null
            && (
               newState.is(Blocks.DEAD_BRAIN_CORAL_BLOCK)
                  || newState.is(Blocks.DEAD_TUBE_CORAL_BLOCK)
                  || newState.is(Blocks.DEAD_BUBBLE_CORAL_BLOCK)
                  || newState.is(Blocks.DEAD_FIRE_CORAL_BLOCK)
                  || newState.is(Blocks.DEAD_HORN_CORAL_BLOCK)
                  || newState.is(Blocks.DEAD_BRAIN_CORAL)
                  || newState.is(Blocks.DEAD_TUBE_CORAL)
                  || newState.is(Blocks.DEAD_BUBBLE_CORAL)
                  || newState.is(Blocks.DEAD_FIRE_CORAL)
                  || newState.is(Blocks.DEAD_HORN_CORAL)
                  || newState.is(Blocks.DEAD_BRAIN_CORAL_FAN)
                  || newState.is(Blocks.DEAD_TUBE_CORAL_FAN)
                  || newState.is(Blocks.DEAD_BUBBLE_CORAL_FAN)
                  || newState.is(Blocks.DEAD_FIRE_CORAL_FAN)
                  || newState.is(Blocks.DEAD_HORN_CORAL_FAN)
                  || newState.is(Blocks.DEAD_BRAIN_CORAL_WALL_FAN)
                  || newState.is(Blocks.DEAD_TUBE_CORAL_WALL_FAN)
                  || newState.is(Blocks.DEAD_BUBBLE_CORAL_WALL_FAN)
                  || newState.is(Blocks.DEAD_FIRE_CORAL_WALL_FAN)
                  || newState.is(Blocks.DEAD_HORN_CORAL_WALL_FAN)
            )) {
            cir.setReturnValue(false);
            cir.cancel();
         }
      } catch (Throwable var7) {
      }
   }
}
