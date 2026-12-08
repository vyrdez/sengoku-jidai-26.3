package com.shioh.sengoku.item;

import com.shioh.sengoku.mixinutil.PlayerEntityAccessor;
import com.shioh.sengoku.registry.TagRegistry;
import com.shioh.sengoku.util.AllowDenyPass;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

public class TetsuboItem extends SweeplessItem {
   public TetsuboItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, BlockTags.AIR, attackDamage, attackSpeed, reach, properties);
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player) {
         float f2 = ((PlayerEntityAccessor)player).bw$getCooldown(0.5F);
         if (f2 >= 0.9F) {
            double dx = target.getX() - attacker.getX();
            double dz = target.getZ() - attacker.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            double strength = 0.25;
            if (len > 1.0E-4) {
               double nx = dx / len;
               double nz = dz / len;
               target.push(nx * strength, 0.08, nz * strength);
            } else {
               Vec3 look = attacker.getLookAngle();
               target.push(look.x * strength, 0.08, look.z * strength);
            }

            target.syncVelocity = true;
         }
      }

      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
   }

   @Override
   public AllowDenyPass bw$canEnchant(ItemStack itemstack, Holder<Enchantment> enchantment) {
      return !enchantment.is(TagRegistry.SHARPNESS_ENCHANTABLE) && !enchantment.is(TagRegistry.SWEEPING_EDGE_ENCHANTABLE)
         ? AllowDenyPass.PASS
         : AllowDenyPass.DENY;
   }
}
