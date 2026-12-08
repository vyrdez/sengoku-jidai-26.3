package com.shioh.sengoku.mixin;

import com.mojang.serialization.DataResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BundleContents.class)
public abstract class BundleContentsWeightMixin {
   private static final Fraction SENGOKU_SPECIAL_ITEM_WEIGHT = Fraction.getFraction(16, 99);
   private static final Fraction SENGOKU_SINGLE_SLOT_WEIGHT = Fraction.getFraction(1, 99);
   private static final Fraction SENGOKU_BUNDLE_IN_BUNDLE_WEIGHT = Fraction.getFraction(4, 99);

   @Inject(method = "getWeight", at = @At("RETURN"), cancellable = true)
   private static void sengoku$reduceSpecialItemBundleWeight(ItemInstance stack, CallbackInfoReturnable<DataResult<Fraction>> cir) {
      if (stack != null && stack.count() > 0) {
         BundleContents bundleContents = (BundleContents)stack.get(DataComponents.BUNDLE_CONTENTS);
         if (bundleContents != null) {
            cir.setReturnValue(DataResult.success(SENGOKU_BUNDLE_IN_BUNDLE_WEIGHT.add(bundleContents.weight().result().orElse(Fraction.ZERO))));
         } else {
            Item item = stack.typeHolder().value();
            String descriptionId = item.getDescriptionId();
            boolean isMusicDisc = descriptionId != null && descriptionId.contains("music_disc");
            if (isMusicDisc || item == Items.ENCHANTED_BOOK) {
               cir.setReturnValue(DataResult.success(SENGOKU_SINGLE_SLOT_WEIGHT));
            } else {
               DataResult<Fraction> current = cir.getReturnValue();
               if (current != null && current.result().map(Fraction.ONE::equals).orElse(false)) {
                  if (!(item instanceof TieredItem)
                     && !(item instanceof ArmorItem)
                     && stack.get(DataComponents.TOOL) == null
                     && stack.get(DataComponents.WEAPON) == null
                     && stack.get(DataComponents.EQUIPPABLE) == null) {
                     cir.setReturnValue(DataResult.success(SENGOKU_SINGLE_SLOT_WEIGHT));
                  } else {
                     cir.setReturnValue(DataResult.success(SENGOKU_SPECIAL_ITEM_WEIGHT));
                  }
               }
            }
         }
      }
   }
}
