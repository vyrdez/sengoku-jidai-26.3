package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GravityProcessor.class)
public class GravityProcessorMixin {
   @Shadow
   private Types heightmap;

   @Redirect(method = "processBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
   private int fixStaleWGHeightmap(LevelReader level, Types type, int x, int z) {
      int y = level.getHeight(type, x, z);
      if (type != Types.WORLD_SURFACE_WG && type != Types.OCEAN_FLOOR_WG) {
         return y;
      }

      MutableBlockPos scanPos = new MutableBlockPos(x, y - 1, z);

      while (scanPos.getY() > level.getMinY()) {
         BlockState state = level.getBlockState(scanPos);
         if (!state.getFluidState().isEmpty()
            || !state.isAir()
               && !state.is(BlockTags.REPLACEABLE)
               && !state.is(BlockTags.LOGS)
               && !state.is(BlockTags.FLOWERS)
               && !state.is(BlockTags.LEAVES)) {
            break;
         }

         scanPos.move(0, -1, 0);
      }

      return scanPos.getY() + 1;
   }
}
