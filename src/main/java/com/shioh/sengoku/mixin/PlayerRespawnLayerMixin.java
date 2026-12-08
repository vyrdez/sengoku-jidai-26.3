package com.shioh.sengoku.mixin;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Unit;
import com.shioh.sengoku.block.GrassBedBlock;
import com.shioh.sengoku.util.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer.RespawnConfig;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerRespawnLayerMixin {
   @Unique
   private boolean sengoku$sleptInGrassBed = false;

   @Inject(method = "startSleepInBed", at = @At("HEAD"))
   private void sengoku$captureBedType(
      AbstractBedBlock bedBlock, BlockState state, BedRule bedRule, BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir
   ) {
      if ((Object)this instanceof ServerPlayer self) {
         this.sengoku$sleptInGrassBed = self.level().getBlockState(pos).getBlock() instanceof GrassBedBlock;
      }
   }

   @Inject(method = "startSleepInBed", at = @At("RETURN"))
   private void sengoku$layerRespawn(
      AbstractBedBlock bedBlock, BlockState state, BedRule bedRule, BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir
   ) {
      if ((Object)this instanceof ServerPlayer self) {
         if (!((Either)cir.getReturnValue()).left().isPresent()) {
            RespawnConfig config = self.getRespawnConfig();
            if (config != null && config.respawnData() != null && !this.sengoku$sleptInGrassBed) {
               self.setAttached(ModAttachments.FALLBACK_SPAWN, config.respawnData().globalPos());
            }
         }
      }
   }
}
