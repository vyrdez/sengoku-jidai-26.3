package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetherFungusBlock.class)
public class FungusBonemealMixin {
   @Inject(method = "performBonemeal", at = @At("HEAD"), cancellable = true)
   private void onPerformBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state, BonemealSource bonemealSource, CallbackInfo ci) {
      try {
         boolean isCrimson = state.is(Blocks.CRIMSON_FUNGUS);
         boolean isWarped = state.is(Blocks.WARPED_FUNGUS);
         if (!isCrimson && !isWarped) {
            return;
         }

         BlockState below = world.getBlockState(pos.below());
         boolean validBase = below.is(BlockTags.NYLIUM)
            || below.is(Blocks.DIRT)
            || below.is(Blocks.COARSE_DIRT)
            || below.is(Blocks.PODZOL)
            || below.is(Blocks.GRASS_BLOCK)
            || below.is(Blocks.ROOTED_DIRT);
         if (!validBase) {
            return;
         }

         ResourceKey<Feature> lookup = ResourceKey.create(Registries.FEATURE, Identifier.parse(isCrimson ? "minecraft:bloodgood_tree" : "minecraft:willow_tree"));
         Feature cfg = world.registryAccess().lookupOrThrow(Registries.FEATURE).get(lookup).map(Holder::value).orElse(null);
         if (cfg == null) {
            return;
         }

         world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
         cfg.place(world, world.getChunkSource().getGenerator(), random, pos);
         ci.cancel();
      } catch (Throwable var12) {
      }
   }

   @Inject(method = "isValidBonemealTarget", at = @At("HEAD"), cancellable = true)
   private void onIsValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, BonemealSource bonemealSource, CallbackInfoReturnable<Boolean> cir) {
      try {
         if (!state.is(Blocks.CRIMSON_FUNGUS) && !state.is(Blocks.WARPED_FUNGUS)) {
            return;
         }

         BlockState below = world.getBlockState(pos.below());
         boolean validBase = below.is(BlockTags.NYLIUM)
            || below.is(Blocks.DIRT)
            || below.is(Blocks.COARSE_DIRT)
            || below.is(Blocks.PODZOL)
            || below.is(Blocks.GRASS_BLOCK)
            || below.is(Blocks.ROOTED_DIRT);
         if (validBase) {
            cir.setReturnValue(true);
         }
      } catch (Throwable var7) {
      }
   }
}
