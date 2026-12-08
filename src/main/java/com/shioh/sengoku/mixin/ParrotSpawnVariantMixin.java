package com.shioh.sengoku.mixin;

import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.parrot.Parrot.Variant;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Parrot.class)
public abstract class ParrotSpawnVariantMixin {
   @Inject(method = "finalizeSpawn", at = @At("RETURN"))
   private void sengoku$applyGroupVariant(
      ServerLevelAccessor level,
      DifficultyInstance difficulty,
      EntitySpawnReason spawnType,
      @Nullable SpawnGroupData spawnData,
      CallbackInfoReturnable<SpawnGroupData> cir
   ) {
      Parrot self = (Parrot)(Object)this;

      try {
         BlockPos pos = self.blockPosition();

         try {
            TagKey<Biome> greenTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_green_birds"));
            TagKey<Biome> yellowTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_yellow_birds"));
            TagKey<Biome> redBlueTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_red_blue_birds"));
            TagKey<Biome> greyTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_grey_birds"));
            TagKey<Biome> blueTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_blue_birds"));
            int chosenId = -1;
            if (level.getBiome(pos).is(greenTag)) {
               chosenId = 2;
            } else if (level.getBiome(pos).is(yellowTag)) {
               chosenId = 3;
            } else if (level.getBiome(pos).is(redBlueTag)) {
               try {
                  chosenId = self.getRandom().nextBoolean() ? 0 : 1;
               } catch (Throwable var18) {
               }
            } else if (level.getBiome(pos).is(greyTag)) {
               chosenId = 4;
            } else if (level.getBiome(pos).is(blueTag)) {
               chosenId = 1;
            }

            if (chosenId >= 0) {
               try {
                  self.setVariant(Variant.byId(chosenId));
               } catch (Throwable var17) {
               }
            }
         } catch (Throwable var19) {
         }
      } catch (Throwable var20) {
      }
   }
}
