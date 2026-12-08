package com.shioh.sengoku.mixin;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class VindicatorEliteEntityMixin {
   @Unique
   private static final float SENGOKU_ELITE_SPAWN_CHANCE = 0.08F;
   @Unique
   private static final double SENGOKU_ELITE_MAX_HEALTH = 48.0;
   @Unique
   private static final String SENGOKU_ELITE_TAG = "sengoku_elite";
   @Unique
   private boolean sengoku$vindicatorElite = false;
   @Unique
   private boolean sengoku$vindicatorEliteInitialized = false;

   @Inject(method = "tick", at = @At("TAIL"))
   private void sengoku$initVindicatorEliteOnTick(CallbackInfo ci) {
      if ((Object)this instanceof Vindicator vindicator && !vindicator.level().isClientSide()) {
         if (vindicator.getType() == EntityTypes.VINDICATOR) {
            if (this.sengoku$vindicatorEliteInitialized) {
               if (this.sengoku$vindicatorElite && vindicator.getMainHandItem().isEmpty()) {
                  this.sengoku$applyEliteStatsAndWeapon(vindicator);
               }
            } else {
               this.sengoku$vindicatorEliteInitialized = true;
               boolean elite = this.sengoku$vindicatorElite
                  || vindicator.entityTags().contains("sengoku_elite")
                  || vindicator.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9
                  || vindicator.getRandom().nextFloat() < 0.08F;
               if (elite) {
                  this.sengoku$vindicatorElite = true;
                  vindicator.addTag("sengoku_elite");
                  this.sengoku$applyEliteStatsAndWeapon(vindicator);
               }
            }
         }
      }
   }

   @Unique
   private void sengoku$applyEliteStatsAndWeapon(Vindicator vindicator) {
      try {
         AttributeInstance maxHealth = vindicator.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null && maxHealth.getBaseValue() < 48.0) {
            maxHealth.setBaseValue(48.0);
            vindicator.setHealth(vindicator.getMaxHealth());
         }

         ItemStack weapon = vindicator.getItemBySlot(EquipmentSlot.MAINHAND);
         if (weapon.isEmpty()) {
            weapon = new ItemStack(Items.IRON_SWORD);
            vindicator.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            vindicator.setDropChance(EquipmentSlot.MAINHAND, 0.05F);
         }

         ItemEnchantments current = (ItemEnchantments)weapon.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
         Mutable mutable = new Mutable(current);
         Registry<Enchantment> enchantments = vindicator.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         enchantments.get(Enchantments.SHARPNESS).ifPresent(holder -> mutable.set(holder, 3));
         enchantments.get(Enchantments.UNBREAKING).ifPresent(holder -> mutable.set(holder, 2));
         weapon.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
      } catch (Throwable var7) {
      }
   }
}
