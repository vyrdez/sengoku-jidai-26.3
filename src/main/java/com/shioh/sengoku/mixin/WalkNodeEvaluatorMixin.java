package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DoubleDoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.TripleDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {
   @Inject(method = "getPathType", at = @At("HEAD"), cancellable = true)
   private void sengoku$customDoorPathTypes(PathfindingContext context, int x, int y, int z, CallbackInfoReturnable<PathType> cir) {
      BlockPos pos = new BlockPos(x, y, z);
      BlockState state = context.level().getBlockState(pos);
      if (state.getBlock() instanceof TrapDoorBlock) {
         cir.setReturnValue(PathType.BLOCKED);
      } else {
         if (state.getBlock() instanceof TripleDoorBlock
            && state.getValue(TripleDoorBlock.PART) == TripleDoorBlock.Part.MIDDLE
            && state.getValue(TripleDoorBlock.HALF) == DoubleBlockHalf.LOWER) {
            cir.setReturnValue(state.getValue(TripleDoorBlock.OPEN) ? PathType.DOOR_OPEN : PathType.DOOR_WOOD_CLOSED);
         }

         if (state.getBlock() instanceof DoubleDoorBlock
            && (Boolean)state.getValue(DoubleDoorBlock.SIDE)
            && state.getValue(DoubleDoorBlock.HALF) == DoubleBlockHalf.LOWER) {
            cir.setReturnValue(state.getValue(DoubleDoorBlock.OPEN) ? PathType.DOOR_OPEN : PathType.DOOR_WOOD_CLOSED);
         }
      }
   }
}
