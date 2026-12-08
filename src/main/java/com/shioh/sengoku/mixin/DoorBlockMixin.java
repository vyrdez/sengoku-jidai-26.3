package com.shioh.sengoku.mixin;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.sengokuFabric;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoubleDoorBlock;
import net.minecraft.world.level.block.TripleDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DoorBlock.class)
public abstract class DoorBlockMixin {
   private static final double SLIDE = 13.0;

   @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
   private void hookShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
      BlockState actualState = state;
      if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
         BlockState lower = level.getBlockState(pos.below());
         if (lower.getBlock() instanceof DoorBlock) {
            actualState = lower;
         }
      }

      if (!Blocks.COPPER_DOOR.asList().contains(actualState.getBlock())) {
         boolean open = (Boolean)actualState.getValue(DoorBlock.OPEN);
         if (open) {
            Direction facing = (Direction)actualState.getValue(DoorBlock.FACING);
            DoorHingeSide hinge = (DoorHingeSide)actualState.getValue(DoorBlock.HINGE);

            cir.setReturnValue(switch (facing) {
               case NORTH -> hinge == DoorHingeSide.LEFT ? DoorBlock.box(-13.0, 0.0, 14.0, 3.0, 16.0, 16.0) : DoorBlock.box(13.0, 0.0, 14.0, 29.0, 16.0, 16.0);
               case SOUTH -> hinge == DoorHingeSide.LEFT ? DoorBlock.box(13.0, 0.0, 0.0, 29.0, 16.0, 2.0) : DoorBlock.box(-13.0, 0.0, 0.0, 3.0, 16.0, 2.0);
               case WEST -> hinge == DoorHingeSide.LEFT ? DoorBlock.box(14.0, 0.0, 13.0, 16.0, 16.0, 29.0) : DoorBlock.box(14.0, 0.0, -13.0, 16.0, 16.0, 3.0);
               default -> hinge == DoorHingeSide.LEFT ? DoorBlock.box(0.0, 0.0, -13.0, 2.0, 16.0, 3.0) : DoorBlock.box(0.0, 0.0, 13.0, 2.0, 16.0, 29.0);
            });
         }
      }
   }

   @Inject(method = "isWoodenDoor(Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("HEAD"), cancellable = true)
   private static void sengoku$isWoodenTripleDoor(BlockState state, CallbackInfoReturnable<Boolean> cir) {
      if (state.getBlock() instanceof TripleDoorBlock) {
         TripleDoorBlock t = (TripleDoorBlock)state.getBlock();
         if (Constants.isDoorAiDebugEnabled()) {
            sengokuFabric.LOGGER.info("DoorAI: isWoodenDoor(BlockState) TripleDoorBlock -> {}", t.type().canOpenByHand());
         }

         cir.setReturnValue(t.type().canOpenByHand());
      } else {
         if (state.getBlock() instanceof DoubleDoorBlock) {
            DoubleDoorBlock d = (DoubleDoorBlock)state.getBlock();
            if (Constants.isDoorAiDebugEnabled()) {
               sengokuFabric.LOGGER.info("DoorAI: isWoodenDoor(BlockState) DoubleDoorBlock -> {}", d.type().canOpenByHand());
            }

            cir.setReturnValue(d.type().canOpenByHand());
         }
      }
   }

   @Inject(method = "isWoodenDoor(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
   private static void sengoku$isWoodenDoorByPos(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof TripleDoorBlock) {
         TripleDoorBlock t = (TripleDoorBlock)state.getBlock();
         if (Constants.isDoorAiDebugEnabled()) {
            sengokuFabric.LOGGER.info("DoorAI: isWoodenDoor(Level,Pos) TripleDoorBlock at {} -> {}", pos, t.type().canOpenByHand());
         }

         cir.setReturnValue(t.type().canOpenByHand());
      } else {
         if (state.getBlock() instanceof DoubleDoorBlock) {
            DoubleDoorBlock d = (DoubleDoorBlock)state.getBlock();
            if (Constants.isDoorAiDebugEnabled()) {
               sengokuFabric.LOGGER.info("DoorAI: isWoodenDoor(Level,Pos) DoubleDoorBlock at {} -> {}", pos, d.type().canOpenByHand());
            }

            cir.setReturnValue(d.type().canOpenByHand());
         }
      }
   }
}
