package com.shioh.sengoku.mixin;

import com.shioh.sengoku.worldgen.AutumnalSaplingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SaplingBlock.class)
public class SaplingBiomeGrowthMixin {
   private static final TagKey<Biome> AUTUMNAL_TAG = TagKey.create(Registries.BIOME, Identifier.parse("shioh:collections/autumnal"));

   @Inject(method = "advanceTree", at = @At("HEAD"), cancellable = true)
   private void onAdvanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random, CallbackInfo ci) {
      try {
         Block saplingBlock = state.getBlock();
         boolean inAutumnalBiome = level.getBiome(pos).is(AUTUMNAL_TAG);
         boolean hasSingle = AutumnalSaplingData.AUTUMNAL_OVERRIDES.containsKey(saplingBlock);
         boolean hasMega = AutumnalSaplingData.AUTUMNAL_MEGA_OVERRIDES.containsKey(saplingBlock);
         boolean hasGlobal = AutumnalSaplingData.GLOBAL_OVERRIDES.containsKey(saplingBlock);
         if (!hasSingle && !hasMega && !hasGlobal) {
            return;
         }

         if (hasMega) {
            BlockPos origin = findTwoByTwoOrigin(level, pos, saplingBlock);
            if (origin != null) {
               if (inAutumnalBiome) {
                  placeMega(level, origin, state, saplingBlock, random, ci);
               }

               return;
            }
         }

         if (inAutumnalBiome && hasSingle) {
            Identifier featureId = AutumnalSaplingData.AUTUMNAL_OVERRIDES.get(saplingBlock);
            placeSingle(level, pos, state, featureId, random, ci);
            return;
         }

         if (hasGlobal) {
            Identifier featureId = AutumnalSaplingData.GLOBAL_OVERRIDES.get(saplingBlock);
            placeSingle(level, pos, state, featureId, random, ci);
         }
      } catch (Throwable var12) {
      }
   }

   private static void placeSingle(ServerLevel level, BlockPos pos, BlockState state, Identifier featureId, RandomSource random, CallbackInfo ci) {
      ResourceKey<Feature> key = ResourceKey.create(Registries.FEATURE, featureId);
      Feature cfg = level.registryAccess().lookupOrThrow(Registries.FEATURE).get(key).map(Holder::value).orElse(null);
      if (cfg != null) {
         level.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
         if (!cfg.place(level, level.getChunkSource().getGenerator(), random, pos)) {
            level.setBlock(pos, state, 4);
         }

         ci.cancel();
      }
   }

   private static void placeMega(ServerLevel level, BlockPos origin, BlockState state, Block saplingBlock, RandomSource random, CallbackInfo ci) {
      Identifier featureId = AutumnalSaplingData.AUTUMNAL_MEGA_OVERRIDES.get(saplingBlock);
      ResourceKey<Feature> key = ResourceKey.create(Registries.FEATURE, featureId);
      Feature cfg = level.registryAccess().lookupOrThrow(Registries.FEATURE).get(key).map(Holder::value).orElse(null);
      if (cfg != null) {
         BlockPos ne = origin.east();
         BlockPos sw = origin.south();
         BlockPos se = origin.east().south();
         level.setBlock(origin, Blocks.AIR.defaultBlockState(), 4);
         level.setBlock(ne, Blocks.AIR.defaultBlockState(), 4);
         level.setBlock(sw, Blocks.AIR.defaultBlockState(), 4);
         level.setBlock(se, Blocks.AIR.defaultBlockState(), 4);
         if (!cfg.place(level, level.getChunkSource().getGenerator(), random, origin)) {
            level.setBlock(origin, state, 4);
            level.setBlock(ne, state, 4);
            level.setBlock(sw, state, 4);
            level.setBlock(se, state, 4);
         }

         ci.cancel();
      }
   }

   private static BlockPos findTwoByTwoOrigin(ServerLevel level, BlockPos pos, Block saplingBlock) {
      for (int dx = 0; dx >= -1; dx--) {
         for (int dz = 0; dz >= -1; dz--) {
            BlockPos origin = pos.offset(dx, 0, dz);
            if (isTwoByTwoOfType(level, origin, saplingBlock)) {
               return origin;
            }
         }
      }

      return null;
   }

   private static boolean isTwoByTwoOfType(ServerLevel level, BlockPos origin, Block saplingBlock) {
      return level.getBlockState(origin).is(saplingBlock)
         && level.getBlockState(origin.east()).is(saplingBlock)
         && level.getBlockState(origin.south()).is(saplingBlock)
         && level.getBlockState(origin.east().south()).is(saplingBlock);
   }
}
