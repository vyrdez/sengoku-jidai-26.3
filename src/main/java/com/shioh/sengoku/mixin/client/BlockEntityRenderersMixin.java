package com.shioh.sengoku.mixin.client;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(BlockEntityRenderers.class)
public class BlockEntityRenderersMixin {
   @Shadow
   @Final
   private static Map<BlockEntityType<?>, BlockEntityRendererProvider<?, ?>> PROVIDERS;

   @Inject(method = "register", at = @At("TAIL"))
   private static void injectedRegisterAtTail(
      BlockEntityType<?> type, BlockEntityRendererProvider<?, ?> factory, CallbackInfo ci
   ) {
      // Beds are no longer block entities in MC 26.3 (BlockEntityTypes.BED was removed).
   }
}
