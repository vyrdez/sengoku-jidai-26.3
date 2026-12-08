package com.shioh.sengoku.item;

import com.shioh.sengoku.registry.TagRegistry;
import com.shioh.sengoku.util.AllowDenyPass;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class TantoItem extends SweeplessItem {
   public TantoItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, BlockTags.SWORD_EFFICIENT, attackDamage, attackSpeed, reach, properties);
   }

   public long getStealthOneShotCooldownTicks() {
      Tier t = this.getTier();
      if (t == Tiers.WOOD) {
         return 600L;
      } else if (t == Tiers.STONE) {
         return 400L;
      } else if (t == Tiers.IRON) {
         return 200L;
      } else if (t == Tiers.GOLD) {
         return 200L;
      } else if (t == Tiers.DIAMOND) {
         return 100L;
      } else {
         return t == Tiers.NETHERITE ? 80L : 100L;
      }
   }

   @Override
   public AllowDenyPass bw$canEnchant(ItemStack itemstack, Holder<Enchantment> enchantment) {
      if (enchantment.is(Enchantments.SWIFT_SNEAK)) {
         return AllowDenyPass.ALLOW;
      } else {
         return !enchantment.is(TagRegistry.MIGHT_ENCHANTABLE) && !enchantment.is(TagRegistry.SWEEPING_EDGE_ENCHANTABLE)
            ? AllowDenyPass.PASS
            : AllowDenyPass.DENY;
      }
   }
}
