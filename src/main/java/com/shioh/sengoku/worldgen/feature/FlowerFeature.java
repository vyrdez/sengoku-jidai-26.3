package com.shioh.sengoku.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public record FlowerFeature(
   Holder<PlacedFeature> feature,
   int tries,
   int xzSpread,
   int ySpread
) implements Feature {
   public static final MapCodec<FlowerFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            PlacedFeature.CODEC.fieldOf("feature").forGetter(FlowerFeature::feature),
            Codec.intRange(1, 256).fieldOf("tries").forGetter(FlowerFeature::tries),
            Codec.intRange(0, 256).fieldOf("xz_spread").forGetter(FlowerFeature::xzSpread),
            Codec.intRange(0, 256).fieldOf("y_spread").forGetter(FlowerFeature::ySpread)
         )
         .apply(i, FlowerFeature::new)
   );

   @Override
   public MapCodec<FlowerFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
      boolean placed = false;
      BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
      for (int i = 0; i < tries; i++) {
         int x = origin.getX() + random.nextInt(xzSpread + 1) - random.nextInt(xzSpread + 1);
         int y = origin.getY() + random.nextInt(ySpread + 1) - random.nextInt(ySpread + 1);
         int z = origin.getZ() + random.nextInt(xzSpread + 1) - random.nextInt(xzSpread + 1);
         mutable.set(x, y, z);
         if (feature.value().place(level, generator, random, mutable)) {
            placed = true;
         }
      }
      return placed;
   }
}
