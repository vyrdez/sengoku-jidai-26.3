package com.shioh.sengoku.mixin;

import com.shioh.sengoku.item.TantoItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin {
   @Shadow
   private RandomSource random;
   @Shadow
   private DataSlot enchantmentSeed;

   @Inject(method = "getEnchantmentList", at = @At("HEAD"), cancellable = true)
   private void sengoku$addSwiftSneak(RegistryAccess registryAccess, ItemStack stack, int slot, int cost, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
      if (stack.getItem() instanceof TantoItem) {
         this.random.setSeed(this.enchantmentSeed.get() + slot);
         Optional<Named<Enchantment>> optional = registryAccess.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
         if (optional.isEmpty()) {
            cir.setReturnValue(List.of());
         } else {
            List<Holder<Enchantment>> holders = optional.get().stream().collect(Collectors.toCollection(ArrayList::new));
            registryAccess.lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SWIFT_SNEAK).ifPresent(h -> {
               if (!holders.contains(h)) {
                  holders.add(h);
               }
            });
            List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(this.random, stack, cost, holders.stream());
            boolean hasSwift = false;

            for (EnchantmentInstance ei : list) {
               if (ei.enchantment().is(Enchantments.SWIFT_SNEAK)) {
                  hasSwift = true;
                  break;
               }
            }

            if (!hasSwift) {
               list = new ArrayList<>(list);
               Optional<Reference<Enchantment>> swiftHolderOpt = registryAccess.lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SWIFT_SNEAK);
               if (swiftHolderOpt.isPresent()) {
                  list.add(new EnchantmentInstance((Holder)swiftHolderOpt.get(), 1));
               }
            }

            if (stack.is(Items.BOOK) && list.size() > 1) {
               list.remove(this.random.nextInt(list.size()));
            }

            cir.setReturnValue(list);
         }
      }
   }
}
