package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FireBlock.class)
public class FireBlockNetherMixin {
   @Inject(method = "checkBurnOut", at = @At("HEAD"), cancellable = true)
   private void onCheckBurnOut(Level world, BlockPos pos, int chance, RandomSource random, int age, CallbackInfo ci) {
      if (world != null && isNether(world) && isWoodProduct(world.getBlockState(pos))) {
         ci.cancel();
      }
   }

   @Inject(method = "getIgniteOdds(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
   private void onGetIgniteOdds(LevelReader world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
      if (world instanceof Level lvl && isNether(lvl)) {
         for (Direction dir : Direction.values()) {
            if (isWoodProduct(world.getBlockState(pos.relative(dir)))) {
               cir.setReturnValue(0);
               return;
            }
         }
      }
   }

   private static boolean isNether(Level world) {
      try {
         return world.dimension().identifier().getPath().equals("the_nether");
      } catch (Throwable t) {
         return false;
      }
   }

   private static boolean isWoodProduct(BlockState state) {
      if (state == null) {
         return false;
      }

      if (state.is(BlockTags.LEAVES)) {
         return false;
      }

      try {
         if (state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS)) {
            return true;
         }

         try {
            Object block = state.getBlock();
            if (block instanceof FenceBlock
               || block instanceof SlabBlock
               || block instanceof StairBlock
               || block instanceof DoorBlock
               || block instanceof TrapDoorBlock
               || block instanceof ButtonBlock
               || block instanceof FenceGateBlock
               || block instanceof SignBlock) {
               return true;
            }
         } catch (Throwable var2) {
         }
      } catch (Throwable var3) {
      }

      return false;
   }

   @Inject(method = "isValidFireLocation", at = @At("HEAD"), cancellable = true)
   private void onIsValidFireLocation(BlockGetter world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (world == null) {
            return;
         }

         if (!(world instanceof Level lvl)) {
            return;
         }

         if (!isNether(lvl)) {
            return;
         }

         BlockState state = world.getBlockState(pos);
         if (isWoodProduct(state)) {
            cir.setReturnValue(false);
         }
      } catch (Throwable var6) {
      }
   }
}
