package com.shioh.sengoku.mixin;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.Properties.class)
public class BlockPropertiesIdFallbackMixin {
   @Shadow
   private ResourceKey<Block> id;

   @Unique
   private static final AtomicInteger SENGOKU_FALLBACK_SEQ = new AtomicInteger();

   @Unique
   private void sengoku$ensureId() {
      if (this.id == null) {
         this.id = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath("sengoku", "fallback_block_" + SENGOKU_FALLBACK_SEQ.incrementAndGet())
         );
      }
   }

   @Inject(method = "effectiveDrops", at = @At("HEAD"))
   private void sengoku$ensureBlockIdForDrops(CallbackInfoReturnable<Optional<ResourceKey<LootTable>>> cir) {
      this.sengoku$ensureId();
   }

   @Inject(method = "effectiveDescriptionId", at = @At("HEAD"))
   private void sengoku$ensureBlockIdForDescription(CallbackInfoReturnable<String> cir) {
      this.sengoku$ensureId();
   }
}
