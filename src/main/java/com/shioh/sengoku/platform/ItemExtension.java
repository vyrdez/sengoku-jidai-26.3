package com.shioh.sengoku.platform;

import com.shioh.sengoku.util.AllowDenyPass;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface ItemExtension {
   @Internal
   default Item getBwItem() {
      return (Item)this;
   }

   default void bw$setDamage(ItemStack stack, int damage) {
      stack.set(DataComponents.DAMAGE, Mth.clamp(damage, 0, stack.getMaxDamage()));
   }

   default EquipmentSlot bw$getEquipmentSlot(ItemStack stack) {
      net.minecraft.world.item.equipment.Equippable eq = stack.get(DataComponents.EQUIPPABLE);
      return eq != null ? eq.slot() : EquipmentSlot.MAINHAND;
   }

   default void bw$onArmorTick(ItemStack itemstack, Level world, Player player) {
   }

   default boolean bw$canPerformAction(ItemStack stack, String toolAction) {
      return false;
   }

   default AllowDenyPass bw$canEnchant(ItemStack itemstack, Holder<Enchantment> enchantment) {
      return AllowDenyPass.PASS;
   }
}
