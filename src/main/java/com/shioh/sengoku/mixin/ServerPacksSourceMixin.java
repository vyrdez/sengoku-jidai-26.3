package com.shioh.sengoku.mixin;

import com.shioh.sengoku.materialpack.BuiltinModDatapackLoader;
import com.shioh.sengoku.materialpack.ResourceAndDatapackCustomLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerPacksSource.class)
public class ServerPacksSourceMixin {
   @ModifyArg(
      method = "createPackRepository(Ljava/nio/file/Path;Lnet/minecraft/world/level/validation/DirectoryValidator;)Lnet/minecraft/server/packs/repository/PackRepository;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/repository/PackRepository;<init>([Lnet/minecraft/server/packs/repository/RepositorySource;)V")
   )
   private static RepositorySource[] addMaterialDataPackFinder(RepositorySource[] original) {
      ResourceAndDatapackCustomLoader finder = new ResourceAndDatapackCustomLoader(PackType.SERVER_DATA, true);
      RepositorySource[] withCustomFolder = (RepositorySource[])ArrayUtils.add(original, finder);
      return (RepositorySource[])ArrayUtils.add(withCustomFolder, new BuiltinModDatapackLoader());
   }
}
