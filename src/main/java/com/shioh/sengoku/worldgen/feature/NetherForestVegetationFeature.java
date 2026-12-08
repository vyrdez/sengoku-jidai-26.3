package com.shioh.sengoku.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record NetherForestVegetationFeature(
   Holder<BlockStateProvider> stateProvider,
   int spreadWidth,
   int spreadHeight
) implements Feature {
   public static final MapCodec<NetherForestVegetationFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("state_provider").forGetter(NetherForestVegetationFeature::stateProvider),
            Codec.intRange(1, 256).fieldOf("spread_width").forGetter(NetherForestVegetationFeature::spreadWidth),
            Codec.intRange(1, 256).fieldOf("spread_height").forGetter(NetherForestVegetationFeature::spreadHeight)
         )
         .apply(i, NetherForestVegetationFeature::new)
   );

   @Override
   public MapCodec<NetherForestVegetationFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
      if (origin.getY() < level.getMinY() + 1 || origin.getY() + 1 >= level.getMaxY()) {
         return false;
      }
      boolean placed = false;
      int attempts = Math.max(1, spreadWidth * spreadHeight);
      BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
      for (int i = 0; i < attempts; i++) {
         int x = origin.getX() + random.nextInt(spreadWidth * 2 + 1) - spreadWidth;
         int y = origin.getY() + random.nextInt(spreadHeight * 2 + 1) - spreadHeight;
         int z = origin.getZ() + random.nextInt(spreadWidth * 2 + 1) - spreadWidth;
         mutable.set(x, y, z);
         if (mutable.getY() > level.getMinY() && level.isEmptyBlock(mutable)) {
            BlockState state = stateProvider.value().getState(level, random, mutable);
            if (state.canSurvive(level, mutable)) {
               level.setBlock(mutable, state, 2);
               placed = true;
            }
         }
      }
      return placed;
   }
}
