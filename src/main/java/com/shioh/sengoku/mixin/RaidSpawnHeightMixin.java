package com.shioh.sengoku.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Raid.class)
public class RaidSpawnHeightMixin {
   @Redirect(method = "findRandomSpawnPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
   private int sengoku$useNoLeavesHeightmap(ServerLevel level, Types type, int x, int z) {
      return level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }
}
