package com.shioh.sengoku.item;

import com.shioh.sengoku.registry.TagRegistry;
import com.shioh.sengoku.util.AllowDenyPass;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;

public class NaginataItem extends BasicWeaponItem {
   public NaginataItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, BlockTags.SWORD_EFFICIENT, attackDamage, attackSpeed, reach, properties);
   }

   @Override
   public AllowDenyPass bw$canEnchant(ItemStack itemstack, Holder<Enchantment> enchantment) {
      return !enchantment.is(TagRegistry.MIGHT_ENCHANTABLE) && !enchantment.is(TagRegistry.SWEEPING_EDGE_ENCHANTABLE) ? AllowDenyPass.PASS : AllowDenyPass.DENY;
   }
}
