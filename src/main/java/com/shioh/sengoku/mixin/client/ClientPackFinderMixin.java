package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.materialpack.ResourceAndDatapackCustomLoader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.RepositorySource;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(Minecraft.class)
public class ClientPackFinderMixin {
   @ModifyArg(
      method = "<init>",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/packs/repository/PackRepository;<init>([Lnet/minecraft/server/packs/repository/RepositorySource;)V"
      ),
      index = 0
   )
   private RepositorySource[] addMaterialPackFinder(RepositorySource[] original) {
      ResourceAndDatapackCustomLoader finder = new ResourceAndDatapackCustomLoader(PackType.CLIENT_RESOURCES, true);
      return (RepositorySource[])ArrayUtils.add(original, finder);
   }
}
