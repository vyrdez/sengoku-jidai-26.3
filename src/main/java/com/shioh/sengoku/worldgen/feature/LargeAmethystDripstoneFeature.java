package com.shioh.sengoku.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.Fluids;

public record LargeAmethystDripstoneFeature(
   int floorToCeilingSearchRange,
   IntProvider columnRadius,
   FloatProvider heightScale,
   float maxColumnRadiusToCaveHeightRatio,
   FloatProvider stalactiteBluntness,
   FloatProvider stalagmiteBluntness,
   FloatProvider windSpeed,
   int minRadiusForWind,
   float minBluntnessForWind
) implements Feature {
   private static final BlockState TIP_STATE = Blocks.BUDDING_AMETHYST.defaultBlockState();
   private static final BlockState BODY_STATE = Blocks.BUDDING_AMETHYST.defaultBlockState();

   public static final MapCodec<LargeAmethystDripstoneFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.intRange(1, 512).optionalFieldOf("floor_to_ceiling_search_range", 30).forGetter(LargeAmethystDripstoneFeature::floorToCeilingSearchRange),
            IntProviders.codec(1, 16).fieldOf("column_radius").forGetter(LargeAmethystDripstoneFeature::columnRadius),
            FloatProviders.codec(0.0F, 20.0F).fieldOf("height_scale").forGetter(LargeAmethystDripstoneFeature::heightScale),
            Codec.floatRange(0.1F, 1.0F).fieldOf("max_column_radius_to_cave_height_ratio").forGetter(LargeAmethystDripstoneFeature::maxColumnRadiusToCaveHeightRatio),
            FloatProviders.codec(0.1F, 10.0F).fieldOf("stalactite_bluntness").forGetter(LargeAmethystDripstoneFeature::stalactiteBluntness),
            FloatProviders.codec(0.1F, 10.0F).fieldOf("stalagmite_bluntness").forGetter(LargeAmethystDripstoneFeature::stalagmiteBluntness),
            FloatProviders.codec(0.0F, 2.0F).fieldOf("wind_speed").forGetter(LargeAmethystDripstoneFeature::windSpeed),
            Codec.intRange(0, 100).fieldOf("min_radius_for_wind").forGetter(LargeAmethystDripstoneFeature::minRadiusForWind),
            Codec.floatRange(0.0F, 5.0F).fieldOf("min_bluntness_for_wind").forGetter(LargeAmethystDripstoneFeature::minBluntnessForWind)
         )
         .apply(i, LargeAmethystDripstoneFeature::new)
   );

   @Override
   public MapCodec<LargeAmethystDripstoneFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
      OptionalInt floorY = findSurface(level, origin, this.floorToCeilingSearchRange, Direction.DOWN);
      OptionalInt ceilingY = findSurface(level, origin, this.floorToCeilingSearchRange, Direction.UP);
      if (!floorY.isEmpty() && !ceilingY.isEmpty()) {
         int floor = floorY.getAsInt();
         int ceiling = ceilingY.getAsInt();
         int gap = ceiling - floor;
         if (gap < 4) {
            return false;
         }

         float radius = this.columnRadius.sample(random);
         float maxRadiusForGap = gap * this.maxColumnRadiusToCaveHeightRatio;
         radius = Math.min(radius, maxRadiusForGap);
         if (radius < 1.0F) {
            return false;
         }

         float heightScale = this.heightScale.sample(random);
         float stalactiteBluntness = this.stalactiteBluntness.sample(random);
         float stalagmiteBluntness = this.stalagmiteBluntness.sample(random);
         float windSpeed = this.windSpeed.sample(random);
         boolean applyWind = radius >= this.minRadiusForWind && Math.max(stalactiteBluntness, stalagmiteBluntness) >= this.minBluntnessForWind;
         int cx = origin.getX();
         int cz = origin.getZ();
         int r = Mth.ceil(radius);
         float floorReach = Math.max(1.0F, gap * heightScale);
         float ceilingReach = Math.max(1.0F, gap * heightScale);
         float floorP = Mth.lerp(stalagmiteBluntness, 2.0F, 6.0F);
         float ceilingP = Mth.lerp(stalactiteBluntness, 2.0F, 6.0F);
         int topOfFloorCone = Math.min(ceiling, floor + Mth.ceil(floorReach));
         int bottomOfCeilingCone = Math.max(floor, ceiling - Mth.ceil(ceilingReach));

         for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
               for (int y = floor; y <= topOfFloorCone; y++) {
                  float hf = (y - floor) / floorReach;
                  if (!(hf > 1.0F)) {
                     float windX = 0.0F;
                     float windZ = 0.0F;
                     if (applyWind) {
                        float wind = (y - floor) * windSpeed;
                        windX = (float)Math.sin(wind) * radius * 0.3F;
                        windZ = (float)Math.cos(wind) * radius * 0.3F;
                     }

                     float rd = (float)Math.sqrt((dx - windX) * (dx - windX) + (dz - windZ) * (dz - windZ)) / radius;
                     if (!(rd > 1.0F)) {
                        float value = (float)(Math.pow(rd, floorP) + Math.pow(hf, floorP));
                        if (!(value > 1.0F)) {
                           BlockState state = hf > 0.75F ? TIP_STATE : BODY_STATE;
                           placeIfReplaceable(level, cx + dx, y, cz + dz, state);
                        }
                     }
                  }
               }

               for (int y = ceiling; y >= bottomOfCeilingCone; y--) {
                  float hf = (ceiling - y) / ceilingReach;
                  if (!(hf > 1.0F)) {
                     float windX = 0.0F;
                     float windZ = 0.0F;
                     if (applyWind) {
                        float wind = (ceiling - y) * windSpeed;
                        windX = (float)Math.sin(wind) * radius * 0.3F;
                        windZ = (float)Math.cos(wind) * radius * 0.3F;
                     }

                     float rd = (float)Math.sqrt((dx - windX) * (dx - windX) + (dz - windZ) * (dz - windZ)) / radius;
                     if (!(rd > 1.0F)) {
                        float value = (float)(Math.pow(rd, ceilingP) + Math.pow(hf, ceilingP));
                        if (!(value > 1.0F)) {
                           BlockState state = hf > 0.75F ? TIP_STATE : BODY_STATE;
                           placeIfReplaceable(level, cx + dx, y, cz + dz, state);
                        }
                     }
                  }
               }
            }
         }

         anchorToLocalSurface(level, cx, floor, cz, radius, Direction.DOWN, BODY_STATE, 6);
         anchorToLocalSurface(level, cx, ceiling, cz, radius, Direction.UP, BODY_STATE, 6);
         return true;
      } else {
         return false;
      }
   }

   private static void placeIfReplaceable(WorldGenLevel level, int x, int y, int z, BlockState state) {
      BlockPos pos = new BlockPos(x, y, z);
      BlockState current = level.getBlockState(pos);
      if (current.isAir() || current.getFluidState().is(Fluids.WATER) || current.canBeReplaced()) {
         level.setBlock(pos, state, 2);
      }
   }

   private static void anchorToLocalSurface(WorldGenLevel level, int cx, int y, int cz, float radius, Direction dir, BlockState state, int maxExtra) {
      int r = Mth.ceil(radius);

      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (!(dx * dx + dz * dz > radius * radius)) {
               MutableBlockPos pos = new BlockPos(cx + dx, y, cz + dz).mutable();

               for (int i = 0; i < maxExtra; i++) {
                  pos.move(dir);
                  BlockState current = level.getBlockState(pos);
                  if (!current.isAir() && !current.canBeReplaced() && !current.getFluidState().is(Fluids.WATER)) {
                     break;
                  }

                  level.setBlock(pos, state, 2);
               }
            }
         }
      }
   }

   private static OptionalInt findSurface(WorldGenLevel level, BlockPos origin, int range, Direction dir) {
      MutableBlockPos mutable = origin.mutable();

      for (int i = 0; i < range; i++) {
         mutable.move(dir);
         BlockState state = level.getBlockState(mutable);
         if (!state.isAir() && !state.getFluidState().is(Fluids.WATER) && !state.canBeReplaced()) {
            return OptionalInt.of(mutable.getY() - dir.getStepY());
         }
      }

      return OptionalInt.empty();
   }
}
