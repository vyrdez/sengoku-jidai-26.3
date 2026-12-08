package com.shioh.sengoku.mixin;

import net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnderDragonFight.class)
public abstract class EndDragonFightPortalScanFixMixin {
   @Redirect(method = "scanState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;findExitPortal()Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;"), require = 0)
   private BlockPatternMatch sengoku$ignoreExitPortalPatternDuringLegacyScan(EnderDragonFight instance) {
      return null;
   }
}
