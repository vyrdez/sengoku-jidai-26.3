package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.KobayakawaAshigaruEntity;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import com.shioh.sengoku.entity.KobayakawaSoheiEntity;
import com.shioh.sengoku.entity.SatomiAshigaruEntity;
import com.shioh.sengoku.entity.SatomiSamuraiEntity;
import com.shioh.sengoku.entity.SatomiSoheiEntity;
import com.shioh.sengoku.entity.TakedaAshigaruEntity;
import com.shioh.sengoku.entity.TakedaSamuraiEntity;
import com.shioh.sengoku.entity.TakedaSoheiEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.block.entity.BannerPatternLayers.Builder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class OminousBannerReplacementMixin {
   @Unique
   private boolean sengoku$isReplacingBanner = false;

   @Inject(method = "setItemSlot", at = @At("HEAD"), cancellable = true)
   private void replaceBannerInHead(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
      if (!this.sengoku$isReplacingBanner && (Object)this instanceof Mob mob) {
         if (slot == EquipmentSlot.HEAD && stack.getItem() instanceof BannerItem) {
            ci.cancel();
            this.sengoku$isReplacingBanner = true;
            try {
               boolean isSatomi = mob instanceof SatomiAshigaruEntity || mob instanceof SatomiSamuraiEntity || mob instanceof SatomiSoheiEntity;
               boolean isTakeda = mob instanceof TakedaAshigaruEntity || mob instanceof TakedaSamuraiEntity || mob instanceof TakedaSoheiEntity;
               boolean isKobayakawa = mob instanceof KobayakawaAshigaruEntity || mob instanceof KobayakawaSamuraiEntity || mob instanceof KobayakawaSoheiEntity;
               ItemStack customBanner;
               if (isSatomi) {
                  customBanner = new ItemStack(Items.BANNER.red());
               } else if (isTakeda) {
                  customBanner = new ItemStack(Items.BANNER.white());
               } else if (isKobayakawa) {
                  customBanner = new ItemStack(Items.BANNER.blue());
               } else {
                  customBanner = new ItemStack(Items.BANNER.black());
               }

               if (mob.level() != null && mob.level().registryAccess() != null) {
                  Builder builder = new Builder();
                  if (isSatomi) {
                     builder.add(mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.PIGLIN), DyeColor.WHITE);
                  } else if (isTakeda) {
                     builder.add(mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.SKULL), DyeColor.BLACK);
                  } else if (isKobayakawa) {
                     builder.add(mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.MOJANG), DyeColor.WHITE);
                  } else {
                     builder.add(mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.BRICKS), DyeColor.WHITE);
                     builder.add(
                        mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.STRIPE_SMALL), DyeColor.BLACK
                     );
                     builder.add(mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.BORDER), DyeColor.BLACK);
                     builder.add(
                        mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.STRIPE_TOP), DyeColor.BLACK
                     );
                     builder.add(mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.SKULL), DyeColor.YELLOW);
                     builder.add(
                        mob.level().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.CIRCLE_MIDDLE), DyeColor.BLACK
                     );
                  }

                  customBanner.set(DataComponents.BANNER_PATTERNS, builder.build());
               }

               mob.setItemSlot(slot, customBanner);
            } finally {
               this.sengoku$isReplacingBanner = false;
            }
         }
      }
   }
}
