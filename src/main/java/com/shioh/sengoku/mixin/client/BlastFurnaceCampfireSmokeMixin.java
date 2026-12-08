package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(BlastFurnaceBlock.class)
public abstract class BlastFurnaceCampfireSmokeMixin {
   @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
   private void sengoku$spawnCampfireSmoke(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
      if (level instanceof ClientLevel) {
         if (state.hasProperty(BlockStateProperties.LIT) && (Boolean)state.getValue(BlockStateProperties.LIT)) {
            ci.cancel();
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.5;
            double z = pos.getZ() + 0.5;

            for (int i = 0; i < 10; i++) {
               level.addParticle(
                  ParticleTypes.CAMPFIRE_COSY_SMOKE,
                  true,
                  false,
                  x + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                  y + random.nextDouble() + random.nextDouble(),
                  z + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                  0.0,
                  0.07,
                  0.0
               );
            }

            if (random.nextInt(10) == 0) {
               level.playLocalSound(
                  pos.getX() + 0.5,
                  pos.getY() + 0.5,
                  pos.getZ() + 0.5,
                  SoundEvents.CAMPFIRE_CRACKLE,
                  SoundSource.BLOCKS,
                  0.5F + random.nextFloat(),
                  random.nextFloat() * 0.7F + 0.6F,
                  false
               );
            }
         }
      }
   }
}
