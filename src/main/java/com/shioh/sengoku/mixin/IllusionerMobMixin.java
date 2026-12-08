package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.EliteMob;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.struct.WeaponType;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class IllusionerMobMixin {
   @Inject(method = "getLootTable", at = @At("HEAD"), cancellable = true)
   private void sengoku$eliteLoot(CallbackInfoReturnable<Optional<ResourceKey<LootTable>>> cir) {
      if ((Object)this instanceof Illusioner && this instanceof EliteMob elite && elite.sengoku$isElite()) {
         cir.setReturnValue(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("sengoku", "entities/illusioner_elite"))));
      }
   }

   @Inject(method = "populateDefaultEquipmentSlots", at = @At("HEAD"), cancellable = true)
   private void sengoku$shinobiHandWeapon(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
      if ((Object)this instanceof Illusioner self && self.getClass() == Illusioner.class) {
         List<Item> tantos = WeaponRegistry.getItemsByType(WeaponType.TANTO);
         Item weapon = tantos.size() > 2 ? tantos.get(2) : Items.IRON_SWORD;
         self.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
         Item kunai = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("sengoku", "kunai"));
         self.setItemSlot(EquipmentSlot.OFFHAND, kunai != null ? new ItemStack(kunai) : ItemStack.EMPTY);
         ci.cancel();
      }
   }
}
