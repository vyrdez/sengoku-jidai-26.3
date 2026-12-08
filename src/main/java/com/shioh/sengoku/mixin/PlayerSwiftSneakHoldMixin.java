package com.shioh.sengoku.mixin;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.item.TantoItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerSwiftSneakHoldMixin {
   private static final Identifier SENGOKU_TANTO_SWIFT_SNEAK = sengokuFabric.asId("tanto_swift_sneak");
   @org.spongepowered.asm.mixin.Unique
   private int sengoku$appliedSwiftSneakLevel = -1;

   @Inject(method = "tick", at = @At("HEAD"))
   private void sengoku$applyTantoSwiftSneak(CallbackInfo ci) {
      Player player = (Player)(Object)this;
      if (player.level().isClientSide()) {
         return;
      }
      int desiredLevel = 0;
      if (player.isCrouching()) {
         desiredLevel = getSwiftSneakLevel(player, player.getMainHandItem());
         if (desiredLevel <= 0) {
            desiredLevel = getSwiftSneakLevel(player, player.getOffhandItem());
         }
      }
      if (desiredLevel == this.sengoku$appliedSwiftSneakLevel) {
         return;
      }
      this.sengoku$appliedSwiftSneakLevel = desiredLevel;
      if (desiredLevel > 0) {
         applyModifier(player, desiredLevel);
      } else {
         removeModifier(player);
      }
   }

   private static int getSwiftSneakLevel(Player player, ItemStack stack) {
      return !(stack.getItem() instanceof TantoItem)
         ? 0
         : player.level()
            .registryAccess()
            .lookup(Registries.ENCHANTMENT)
            .flatMap(reg -> reg.get(Enchantments.SWIFT_SNEAK))
            .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
            .orElse(0);
   }

   private static void applyModifier(Player player, int level) {
      AttributeInstance attr = player.getAttribute(Attributes.SNEAKING_SPEED);
      if (attr != null) {
         double bonus = 0.15 * level;
         AttributeModifier modifier = new AttributeModifier(SENGOKU_TANTO_SWIFT_SNEAK, bonus, Operation.ADD_VALUE);
         if (attr.getModifier(SENGOKU_TANTO_SWIFT_SNEAK) != null) {
            attr.removeModifier(SENGOKU_TANTO_SWIFT_SNEAK);
         }

         attr.addPermanentModifier(modifier);
      }
   }

   private static void removeModifier(Player player) {
      AttributeInstance attr = player.getAttribute(Attributes.SNEAKING_SPEED);
      if (attr != null && attr.getModifier(SENGOKU_TANTO_SWIFT_SNEAK) != null) {
         attr.removeModifier(SENGOKU_TANTO_SWIFT_SNEAK);
      }
   }
}
