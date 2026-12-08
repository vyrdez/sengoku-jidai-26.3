package com.shioh.sengoku.mixin;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.Properties.class)
public class ItemPropertiesIdFallbackMixin {
   @Shadow
   private ResourceKey<Item> id;

   @Unique
   private static final AtomicInteger SENGOKU_FALLBACK_SEQ = new AtomicInteger();

   @Inject(method = "itemIdOrThrow", at = @At("HEAD"), cancellable = true)
   private void sengoku$fallbackItemId(CallbackInfoReturnable<ResourceKey<Item>> cir) {
      if (this.id == null) {
         this.id = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("sengoku", "fallback_item_" + SENGOKU_FALLBACK_SEQ.incrementAndGet())
         );
         cir.setReturnValue(this.id);
      }
   }
}
